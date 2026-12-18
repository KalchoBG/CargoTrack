package com.cargotrack.service;

import com.cargotrack.exception.BusinessRuleException;
import com.cargotrack.model.*;
import com.cargotrack.model.enums.*;
import com.cargotrack.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock private TripRepository tripRepository;
    @Mock private ShipmentRepository shipmentRepository;
    @Mock private DriverRepository driverRepository;
    @Mock private VehicleRepository vehicleRepository;

    @InjectMocks
    private TripService tripService;

    private Vehicle vehicle;
    private Driver driver;
    private Trip trip;
    private LocalDateTime departure;
    private LocalDateTime arrival;

    @BeforeEach
    void setUp() {
        departure = LocalDateTime.of(2025, 6, 1, 8, 0);
        arrival = LocalDateTime.of(2025, 6, 1, 18, 0);

        vehicle = Vehicle.builder()
                .id(1L).registrationNumber("СА1234АВ")
                .maxWeightKg(10000.0).maxVolumeM3(50.0)
                .fuelConsumptionPer100Km(25.0)
                .status(VehicleStatus.AVAILABLE)
                .build();

        driver = Driver.builder()
                .id(1L).fullName("Иван Иванов Иванов")
                .licenseNumber("BK123456")
                .status(DriverStatus.FREE)
                .build();

        trip = Trip.builder()
                .id(1L).vehicle(vehicle).driver(driver)
                .departureDate(departure).expectedArrival(arrival)
                .status(TripStatus.PLANNED)
                .shipments(new ArrayList<>())
                .build();
    }

    private Shipment shipment(long id, double weight, double volume) {
        return Shipment.builder()
                .id(id).waybillNumber("WB-" + id)
                .weightKg(weight).volumeM3(volume)
                .distanceKm(100.0).basePricePerKm(1.0)
                .originCity("А").destinationCity("Б")
                .status(ShipmentStatus.NEW)
                .build();
    }

    // ----- Създаване на курс -----

    @Test
    void create_succeeds_whenDriverAndVehicleAvailable() {
        when(vehicleRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(vehicle));
        when(driverRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(driver));
        when(tripRepository.findOverlappingTripsForDriver(anyLong(), anyList(), any(), any()))
                .thenReturn(List.of());
        when(tripRepository.findOverlappingTripsForVehicle(anyLong(), anyList(), any(), any()))
                .thenReturn(List.of());
        when(tripRepository.save(any(Trip.class))).thenAnswer(inv -> inv.getArgument(0));

        Trip result = tripService.create(1L, 1L, departure, arrival);

        assertEquals(TripStatus.PLANNED, result.getStatus());
        verify(tripRepository).save(any(Trip.class));
    }

    @Test
    void create_throws_whenArrivalBeforeDeparture() {
        assertThrows(BusinessRuleException.class,
                () -> tripService.create(1L, 1L, arrival, departure));
    }

    @Test
    void create_throws_whenDriverNotFree() {
        driver.setStatus(DriverStatus.ON_LEAVE);
        when(vehicleRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(vehicle));
        when(driverRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(driver));

        assertThrows(BusinessRuleException.class,
                () -> tripService.create(1L, 1L, departure, arrival));
        verify(tripRepository, never()).save(any());
    }

    @Test
    void create_throws_whenVehicleNotAvailable() {
        vehicle.setStatus(VehicleStatus.IN_REPAIR);
        when(vehicleRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(vehicle));
        when(driverRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(driver));

        assertThrows(BusinessRuleException.class,
                () -> tripService.create(1L, 1L, departure, arrival));
    }

    @Test
    void create_throws_whenDriverHasOverlappingTrip() {
        when(vehicleRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(vehicle));
        when(driverRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(driver));
        when(tripRepository.findOverlappingTripsForDriver(eq(1L), anyList(), any(), any()))
                .thenReturn(List.of(trip));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> tripService.create(1L, 1L, departure, arrival));
        assertTrue(ex.getMessage().contains("Шофьорът"));
        verify(tripRepository, never()).save(any());
    }

    @Test
    void create_throws_whenVehicleHasOverlappingTrip() {
        when(vehicleRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(vehicle));
        when(driverRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(driver));
        when(tripRepository.findOverlappingTripsForDriver(anyLong(), anyList(), any(), any()))
                .thenReturn(List.of());
        when(tripRepository.findOverlappingTripsForVehicle(eq(1L), anyList(), any(), any()))
                .thenReturn(List.of(trip));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> tripService.create(1L, 1L, departure, arrival));
        assertTrue(ex.getMessage().contains("Превозното средство"));
    }

    // ----- Прикачане на заявки / капацитет -----

    @Test
    void addShipment_succeeds_whenWithinCapacity() {
        Shipment s = shipment(1L, 5000.0, 20.0);
        when(tripRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(trip));
        when(shipmentRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(s));
        when(shipmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(tripRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        tripService.addShipment(1L, 1L);

        assertEquals(ShipmentStatus.ASSIGNED, s.getStatus());
        assertEquals(trip, s.getTrip());
    }

    @Test
    void addShipment_throws_whenWeightExceedsCapacity() {
        // Капацитет 10000 кг; вече има 6000 кг; нова заявка 5000 кг → 11000 > 10000
        Shipment existing = shipment(1L, 6000.0, 10.0);
        existing.setStatus(ShipmentStatus.ASSIGNED);
        trip.getShipments().add(existing);

        Shipment heavy = shipment(2L, 5000.0, 5.0);

        when(tripRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(trip));
        when(shipmentRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(heavy));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> tripService.addShipment(1L, 2L));
        assertTrue(ex.getMessage().contains("тегло"));
        assertEquals(ShipmentStatus.NEW, heavy.getStatus());
    }

    @Test
    void addShipment_throws_whenVolumeExceedsCapacity() {
        // Капацитет 50 м³; вече има 40 м³; нова заявка 15 м³ → 55 > 50
        Shipment existing = shipment(1L, 1000.0, 40.0);
        existing.setStatus(ShipmentStatus.ASSIGNED);
        trip.getShipments().add(existing);

        Shipment bulky = shipment(2L, 100.0, 15.0);

        when(tripRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(trip));
        when(shipmentRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(bulky));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> tripService.addShipment(1L, 2L));
        assertTrue(ex.getMessage().contains("обем"));
    }

    @Test
    void addShipment_throws_whenShipmentNotNew() {
        Shipment s = shipment(1L, 100.0, 5.0);
        s.setStatus(ShipmentStatus.DELIVERED);

        when(tripRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(trip));
        when(shipmentRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(s));

        assertThrows(BusinessRuleException.class, () -> tripService.addShipment(1L, 1L));
    }

    @Test
    void addShipment_throws_whenTripNotPlanned() {
        trip.setStatus(TripStatus.ACTIVE);
        when(tripRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(trip));

        assertThrows(BusinessRuleException.class, () -> tripService.addShipment(1L, 1L));
    }

    // ----- Старт / край на курс (статус преходи) -----

    @Test
    void startTrip_transitionsAllStatuses() {
        Shipment s = shipment(1L, 100.0, 5.0);
        s.setStatus(ShipmentStatus.ASSIGNED);
        s.setTrip(trip);
        trip.getShipments().add(s);

        when(tripRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(shipmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        tripService.startTrip(1L);

        assertEquals(TripStatus.ACTIVE, trip.getStatus());
        assertEquals(DriverStatus.ON_TRIP, driver.getStatus());
        assertEquals(VehicleStatus.ON_TRIP, vehicle.getStatus());
        assertEquals(ShipmentStatus.IN_TRANSIT, s.getStatus());
    }

    @Test
    void startTrip_throws_whenEmpty() {
        when(tripRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(trip));
        assertThrows(BusinessRuleException.class, () -> tripService.startTrip(1L));
    }

    @Test
    void completeTrip_transitionsAllStatuses() {
        trip.setStatus(TripStatus.ACTIVE);
        driver.setStatus(DriverStatus.ON_TRIP);
        vehicle.setStatus(VehicleStatus.ON_TRIP);

        Shipment s = shipment(1L, 100.0, 5.0);
        s.setStatus(ShipmentStatus.IN_TRANSIT);
        trip.getShipments().add(s);

        when(tripRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(shipmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        tripService.completeTrip(1L);

        assertEquals(TripStatus.COMPLETED, trip.getStatus());
        assertEquals(DriverStatus.FREE, driver.getStatus());
        assertEquals(VehicleStatus.AVAILABLE, vehicle.getStatus());
        assertEquals(ShipmentStatus.DELIVERED, s.getStatus());
    }

    @Test
    void cancelTrip_returnsShipmentsToNew() {
        Shipment s = shipment(1L, 100.0, 5.0);
        s.setStatus(ShipmentStatus.ASSIGNED);
        s.setTrip(trip);
        trip.getShipments().add(s);

        when(tripRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(shipmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        tripService.cancelTrip(1L);

        assertEquals(TripStatus.CANCELLED, trip.getStatus());
        assertEquals(ShipmentStatus.NEW, s.getStatus());
        assertNull(s.getTrip());
    }
}
