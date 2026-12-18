package com.cargotrack.service;

import com.cargotrack.exception.BusinessRuleException;
import com.cargotrack.exception.ResourceNotFoundException;
import com.cargotrack.model.Driver;
import com.cargotrack.model.Shipment;
import com.cargotrack.model.Trip;
import com.cargotrack.model.Vehicle;
import com.cargotrack.model.enums.DriverStatus;
import com.cargotrack.model.enums.ShipmentStatus;
import com.cargotrack.model.enums.TripStatus;
import com.cargotrack.model.enums.VehicleStatus;
import com.cargotrack.repository.DriverRepository;
import com.cargotrack.repository.ShipmentRepository;
import com.cargotrack.repository.TripRepository;
import com.cargotrack.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Бизнес логика за курсове (маршрути):
 * – създаване на курс с проверка за наличност на шофьор и превозно средство
 * – прикачане на заявки с проверка на капацитета (тегло + обем)
 * – старт/край на курс с транзакционна смяна на статуси
 */
@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final ShipmentRepository shipmentRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;

    private static final List<TripStatus> ACTIVE_STATUSES =
            List.of(TripStatus.PLANNED, TripStatus.ACTIVE);

    public List<Trip> findAll() {
        return tripRepository.findByDeletedFalse();
    }

    public Trip findById(Long id) {
        return tripRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Курс", id));
    }

    public List<Trip> findByStatus(TripStatus status) {
        return tripRepository.findByDeletedFalseAndStatus(status);
    }

    /**
     * Създава нов курс. Валидира, че шофьорът и превозното средство
     * са налични и нямат застъпващ се активен курс.
     */
    @Transactional
    public Trip create(Long vehicleId, Long driverId,
                       LocalDateTime departure, LocalDateTime arrival) {

        if (departure == null || arrival == null) {
            throw new BusinessRuleException("Датите на тръгване и пристигане са задължителни");
        }
        if (!arrival.isAfter(departure)) {
            throw new BusinessRuleException("Очакваното пристигане трябва да е след тръгването");
        }

        Vehicle vehicle = vehicleRepository.findByIdAndDeletedFalse(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Превозно средство", vehicleId));
        Driver driver = driverRepository.findByIdAndDeletedFalse(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Шофьор", driverId));

        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new BusinessRuleException(
                    "Превозното средство не е налично (статус: " + vehicle.getStatus().getDisplayName() + ")");
        }
        if (driver.getStatus() != DriverStatus.FREE) {
            throw new BusinessRuleException(
                    "Шофьорът не е свободен (статус: " + driver.getStatus().getDisplayName() + ")");
        }

        checkOverlaps(vehicleId, driverId, departure, arrival);

        Trip trip = Trip.builder()
                .vehicle(vehicle)
                .driver(driver)
                .departureDate(departure)
                .expectedArrival(arrival)
                .status(TripStatus.PLANNED)
                .deleted(false)
                .build();
        return tripRepository.save(trip);
    }

    /**
     * Прикачва заявка към курс след проверка на капацитета.
     * Заявката трябва да е със статус Нова и да не е прикачена другаде.
     */
    @Transactional
    public Trip addShipment(Long tripId, Long shipmentId) {
        Trip trip = findById(tripId);
        if (trip.getStatus() != TripStatus.PLANNED) {
            throw new BusinessRuleException(
                    "Заявки могат да се добавят само към планиран курс");
        }

        Shipment shipment = shipmentRepository.findByIdAndDeletedFalse(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка", shipmentId));

        if (shipment.getStatus() != ShipmentStatus.NEW) {
            throw new BusinessRuleException(
                    "Само нови заявки могат да се разпределят (текущ статус: "
                    + shipment.getStatus().getDisplayName() + ")");
        }
        if (shipment.getTrip() != null) {
            throw new BusinessRuleException("Заявката вече е разпределена към друг курс");
        }

        checkCapacity(trip, shipment);

        shipment.setTrip(trip);
        shipment.setStatus(ShipmentStatus.ASSIGNED);
        shipmentRepository.save(shipment);

        trip.getShipments().add(shipment);
        return tripRepository.save(trip);
    }

    /** Премахва заявка от планиран курс. */
    @Transactional
    public Trip removeShipment(Long tripId, Long shipmentId) {
        Trip trip = findById(tripId);
        if (trip.getStatus() != TripStatus.PLANNED) {
            throw new BusinessRuleException(
                    "Заявки могат да се премахват само от планиран курс");
        }
        Shipment shipment = shipmentRepository.findByIdAndDeletedFalse(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка", shipmentId));

        shipment.setTrip(null);
        shipment.setStatus(ShipmentStatus.NEW);
        shipmentRepository.save(shipment);

        trip.getShipments().removeIf(s -> s.getId().equals(shipmentId));
        return tripRepository.save(trip);
    }

    /**
     * Стартира курса – транзакционно:
     * курс → ACTIVE, шофьор → ON_TRIP, превозно средство → ON_TRIP,
     * всички заявки → IN_TRANSIT.
     */
    @Transactional
    public Trip startTrip(Long tripId) {
        Trip trip = findById(tripId);
        if (trip.getStatus() != TripStatus.PLANNED) {
            throw new BusinessRuleException("Само планиран курс може да бъде стартиран");
        }
        if (trip.getShipments().isEmpty()) {
            throw new BusinessRuleException("Курс без заявки не може да бъде стартиран");
        }

        trip.setStatus(TripStatus.ACTIVE);
        trip.getDriver().setStatus(DriverStatus.ON_TRIP);
        trip.getVehicle().setStatus(VehicleStatus.ON_TRIP);

        for (Shipment s : trip.getShipments()) {
            if (s.getStatus() == ShipmentStatus.ASSIGNED) {
                s.setStatus(ShipmentStatus.IN_TRANSIT);
                shipmentRepository.save(s);
            }
        }

        driverRepository.save(trip.getDriver());
        vehicleRepository.save(trip.getVehicle());
        return tripRepository.save(trip);
    }

    /**
     * Приключва курса – транзакционно:
     * курс → COMPLETED, шофьор → FREE, превозно средство → AVAILABLE,
     * всички заявки в транзит → DELIVERED.
     */
    @Transactional
    public Trip completeTrip(Long tripId) {
        Trip trip = findById(tripId);
        if (trip.getStatus() != TripStatus.ACTIVE) {
            throw new BusinessRuleException("Само активен курс може да бъде приключен");
        }

        trip.setStatus(TripStatus.COMPLETED);
        trip.getDriver().setStatus(DriverStatus.FREE);
        trip.getVehicle().setStatus(VehicleStatus.AVAILABLE);

        for (Shipment s : trip.getShipments()) {
            if (s.getStatus() == ShipmentStatus.IN_TRANSIT) {
                s.setStatus(ShipmentStatus.DELIVERED);
                shipmentRepository.save(s);
            }
        }

        driverRepository.save(trip.getDriver());
        vehicleRepository.save(trip.getVehicle());
        return tripRepository.save(trip);
    }

    /** Отказва планиран курс – заявките се връщат в статус Нова. */
    @Transactional
    public Trip cancelTrip(Long tripId) {
        Trip trip = findById(tripId);
        if (trip.getStatus() != TripStatus.PLANNED) {
            throw new BusinessRuleException("Само планиран курс може да бъде отказан");
        }

        for (Shipment s : trip.getShipments()) {
            s.setTrip(null);
            s.setStatus(ShipmentStatus.NEW);
            shipmentRepository.save(s);
        }
        trip.getShipments().clear();
        trip.setStatus(TripStatus.CANCELLED);
        return tripRepository.save(trip);
    }

    // ----- Вътрешни проверки -----

    /** Проверка за застъпващ се активен курс на шофьора или превозното средство. */
    private void checkOverlaps(Long vehicleId, Long driverId,
                               LocalDateTime departure, LocalDateTime arrival) {
        List<Trip> driverOverlaps = tripRepository.findOverlappingTripsForDriver(
                driverId, ACTIVE_STATUSES, departure, arrival);
        if (!driverOverlaps.isEmpty()) {
            throw new BusinessRuleException(
                    "Шофьорът вече има активен курс в този период (курс #"
                    + driverOverlaps.get(0).getId() + ")");
        }

        List<Trip> vehicleOverlaps = tripRepository.findOverlappingTripsForVehicle(
                vehicleId, ACTIVE_STATUSES, departure, arrival);
        if (!vehicleOverlaps.isEmpty()) {
            throw new BusinessRuleException(
                    "Превозното средство вече има активен курс в този период (курс #"
                    + vehicleOverlaps.get(0).getId() + ")");
        }
    }

    /** Проверка дали заявката не надвишава капацитета на превозното средство. */
    private void checkCapacity(Trip trip, Shipment shipment) {
        double currentWeight = trip.getTotalWeightKg();
        double currentVolume = trip.getTotalVolumeM3();
        double newWeight = currentWeight + shipment.getWeightKg();
        double newVolume = currentVolume + shipment.getVolumeM3();

        Vehicle vehicle = trip.getVehicle();

        if (newWeight > vehicle.getMaxWeightKg()) {
            throw new BusinessRuleException(String.format(
                    "Надвишен капацитет по тегло: %.1f кг + %.1f кг = %.1f кг > максимум %.1f кг",
                    currentWeight, shipment.getWeightKg(), newWeight, vehicle.getMaxWeightKg()));
        }
        if (newVolume > vehicle.getMaxVolumeM3()) {
            throw new BusinessRuleException(String.format(
                    "Надвишен капацитет по обем: %.1f м³ + %.1f м³ = %.1f м³ > максимум %.1f м³",
                    currentVolume, shipment.getVolumeM3(), newVolume, vehicle.getMaxVolumeM3()));
        }
    }
}
