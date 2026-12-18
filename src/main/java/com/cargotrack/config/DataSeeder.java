package com.cargotrack.config;

import com.cargotrack.model.*;
import com.cargotrack.model.enums.*;
import com.cargotrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Зарежда примерни данни при първо стартиране (само ако базата е празна).
 * Деактивира се с профила "no-seed": { spring.profiles.active=no-seed }
 */
@Component
@Profile("!no-seed")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ClientRepository clientRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final ShipmentRepository shipmentRepository;
    private final TripRepository tripRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (clientRepository.count() > 0) {
            return; // базата вече има данни
        }

        // ----- Клиенти -----
        Client c1 = clientRepository.save(Client.builder()
                .name("Балкан Логистик ООД").eik("BG123456789")
                .phone("+359 2 555 1234").email("office@balkan-logistics.bg")
                .type(ClientType.COMPANY).loyalCustomer(true).build());

        Client c2 = clientRepository.save(Client.builder()
                .name("Електроникс България ЕАД").eik("BG987654321")
                .phone("+359 2 555 9876").email("logistics@electronics.bg")
                .type(ClientType.COMPANY).loyalCustomer(true).build());

        Client c3 = clientRepository.save(Client.builder()
                .name("Иван Петров").eik("BG111222333")
                .phone("+359 88 555 4321").email("ivan.petrov@mail.bg")
                .type(ClientType.PRIVATE).loyalCustomer(false).build());

        Client c4 = clientRepository.save(Client.builder()
                .name("СтройМаркет ООД").eik("BG444555666")
                .phone("+359 32 555 777").email("office@stroymarket.bg")
                .type(ClientType.COMPANY).loyalCustomer(false).build());

        // ----- Шофьори -----
        Driver d1 = driverRepository.save(Driver.builder()
                .fullName("Иван Иванов Иванов").licenseNumber("BK-1001")
                .categories("B, C, CE").status(DriverStatus.FREE).build());

        Driver d2 = driverRepository.save(Driver.builder()
                .fullName("Петър Петров Петров").licenseNumber("BK-1002")
                .categories("C, CE").status(DriverStatus.FREE).build());

        Driver d3 = driverRepository.save(Driver.builder()
                .fullName("Георги Георгиев Георгиев").licenseNumber("BK-1003")
                .categories("B, C").status(DriverStatus.FREE).build());

        Driver d4 = driverRepository.save(Driver.builder()
                .fullName("Николай Николаев Николаев").licenseNumber("BK-1004")
                .categories("CE").status(DriverStatus.ON_LEAVE).build());

        // ----- Превозни средства -----
        Vehicle v1 = vehicleRepository.save(Vehicle.builder()
                .registrationNumber("СА 1234 АВ").maxWeightKg(12000.0)
                .maxVolumeM3(60.0).fuelConsumptionPer100Km(28.5)
                .status(VehicleStatus.AVAILABLE).build());

        Vehicle v2 = vehicleRepository.save(Vehicle.builder()
                .registrationNumber("В 5678 КК").maxWeightKg(8000.0)
                .maxVolumeM3(40.0).fuelConsumptionPer100Km(22.0)
                .status(VehicleStatus.AVAILABLE).build());

        Vehicle v3 = vehicleRepository.save(Vehicle.builder()
                .registrationNumber("П 9012 ММ").maxWeightKg(3500.0)
                .maxVolumeM3(20.0).fuelConsumptionPer100Km(12.5)
                .status(VehicleStatus.AVAILABLE).build());

        Vehicle v4 = vehicleRepository.save(Vehicle.builder()
                .registrationNumber("СА 3456 СС").maxWeightKg(18000.0)
                .maxVolumeM3(90.0).fuelConsumptionPer100Km(35.0)
                .status(VehicleStatus.IN_REPAIR).build());

        // ----- Заявки -----
        Shipment s1 = shipmentRepository.save(Shipment.builder()
                .waybillNumber("WB-2025-001").client(c1)
                .originCity("София").destinationCity("Варна")
                .distanceKm(470.0).weightKg(3500.0).volumeM3(15.0)
                .basePricePerKm(1.80).status(ShipmentStatus.NEW).build());

        Shipment s2 = shipmentRepository.save(Shipment.builder()
                .waybillNumber("WB-2025-002").client(c2)
                .originCity("Пловдив").destinationCity("Бургас")
                .distanceKm(300.0).weightKg(1200.0).volumeM3(8.0)
                .basePricePerKm(2.00).status(ShipmentStatus.NEW).build());

        Shipment s3 = shipmentRepository.save(Shipment.builder()
                .waybillNumber("WB-2025-003").client(c1)
                .originCity("София").destinationCity("Пловдив")
                .distanceKm(150.0).weightKg(800.0).volumeM3(4.0)
                .basePricePerKm(2.20).status(ShipmentStatus.NEW).build());

        Shipment s4 = shipmentRepository.save(Shipment.builder()
                .waybillNumber("WB-2025-004").client(c3)
                .originCity("Варна").destinationCity("София")
                .distanceKm(470.0).weightKg(150.0).volumeM3(2.0)
                .basePricePerKm(2.50).status(ShipmentStatus.NEW).build());

        Shipment s5 = shipmentRepository.save(Shipment.builder()
                .waybillNumber("WB-2025-005").client(c4)
                .originCity("Русе").destinationCity("София")
                .distanceKm(320.0).weightKg(5500.0).volumeM3(25.0)
                .basePricePerKm(1.60).status(ShipmentStatus.NEW).build());

        Shipment s6 = shipmentRepository.save(Shipment.builder()
                .waybillNumber("WB-2025-006").client(c2)
                .originCity("Бургас").destinationCity("Пловдив")
                .distanceKm(270.0).weightKg(2000.0).volumeM3(10.0)
                .basePricePerKm(1.90).status(ShipmentStatus.NEW).build());

        // ----- Един завършен курс с доставени заявки (за справките) -----
        Driver dDone = driverRepository.save(Driver.builder()
                .fullName("Стоян Стоянов Стоянов").licenseNumber("BK-1005")
                .categories("C, CE").status(DriverStatus.FREE).build());

        Trip completedTrip = Trip.builder()
                .vehicle(v2).driver(dDone)
                .departureDate(LocalDateTime.now().minusDays(10))
                .expectedArrival(LocalDateTime.now().minusDays(9))
                .status(TripStatus.COMPLETED)
                .build();
        completedTrip = tripRepository.save(completedTrip);

        Shipment delivered1 = shipmentRepository.save(Shipment.builder()
                .waybillNumber("WB-2025-000").client(c1)
                .originCity("София").destinationCity("Бургас")
                .distanceKm(390.0).weightKg(2500.0).volumeM3(12.0)
                .basePricePerKm(1.70).status(ShipmentStatus.DELIVERED)
                .trip(completedTrip).build());

        Shipment delivered2 = shipmentRepository.save(Shipment.builder()
                .waybillNumber("WB-2025-00A").client(c2)
                .originCity("София").destinationCity("Варна")
                .distanceKm(470.0).weightKg(1800.0).volumeM3(9.0)
                .basePricePerKm(1.80).status(ShipmentStatus.DELIVERED)
                .trip(completedTrip).build());

        // ----- Един активен курс (в транзит) -----
        Trip activeTrip = Trip.builder()
                .vehicle(v1).driver(d1)
                .departureDate(LocalDateTime.now().minusHours(3))
                .expectedArrival(LocalDateTime.now().plusHours(5))
                .status(TripStatus.ACTIVE)
                .build();
        activeTrip = tripRepository.save(activeTrip);

        d1.setStatus(DriverStatus.ON_TRIP);
        driverRepository.save(d1);
        v1.setStatus(VehicleStatus.ON_TRIP);
        vehicleRepository.save(v1);

        Shipment inTransit = shipmentRepository.save(Shipment.builder()
                .waybillNumber("WB-2025-007").client(c4)
                .originCity("София").destinationCity("Русе")
                .distanceKm(320.0).weightKg(4000.0).volumeM3(20.0)
                .basePricePerKm(1.70).status(ShipmentStatus.IN_TRANSIT)
                .trip(activeTrip).build());
    }
}
