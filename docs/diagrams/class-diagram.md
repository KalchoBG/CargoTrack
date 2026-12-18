# Клас диаграма – CargoTrack

## Домейн модел (model пакет)

```mermaid
classDiagram
    class Client {
        +Long id
        +String name
        +String eik
        +String phone
        +String email
        +ClientType type
        +boolean loyalCustomer
        +boolean deleted
        +List~Shipment~ shipments
    }

    class Driver {
        +Long id
        +String fullName
        +String licenseNumber
        +String categories
        +DriverStatus status
        +boolean deleted
    }

    class Vehicle {
        +Long id
        +String registrationNumber
        +Double maxWeightKg
        +Double maxVolumeM3
        +Double fuelConsumptionPer100Km
        +VehicleStatus status
        +boolean deleted
    }

    class Shipment {
        +Long id
        +String waybillNumber
        +Client client
        +Trip trip
        +String originCity
        +String destinationCity
        +Double distanceKm
        +Double weightKg
        +Double volumeM3
        +Double basePricePerKm
        +ShipmentStatus status
        +LocalDateTime createdAt
        +boolean deleted
    }

    class Trip {
        +Long id
        +Vehicle vehicle
        +Driver driver
        +List~Shipment~ shipments
        +LocalDateTime departureDate
        +LocalDateTime expectedArrival
        +TripStatus status
        +boolean deleted
        +getTotalWeightKg() double
        +getTotalVolumeM3() double
        +getWeightUtilizationPercent() double
        +getVolumeUtilizationPercent() double
    }

    class ClientType {
        <<enumeration>>
        PRIVATE
        COMPANY
    }

    class DriverStatus {
        <<enumeration>>
        FREE
        ON_TRIP
        ON_LEAVE
    }

    class VehicleStatus {
        <<enumeration>>
        AVAILABLE
        ON_TRIP
        IN_REPAIR
        RETIRED
    }

    class ShipmentStatus {
        <<enumeration>>
        NEW
        ASSIGNED
        IN_TRANSIT
        DELIVERED
        REJECTED
    }

    class TripStatus {
        <<enumeration>>
        PLANNED
        ACTIVE
        COMPLETED
        CANCELLED
    }

    Client "1" --> "*" Shipment : shipments
    Trip "1" --> "*" Shipment : shipments
    Shipment "*" --> "0..1" Trip : trip
    Shipment "*" --> "1" Client : client
    Trip "*" --> "1" Vehicle : vehicle
    Trip "*" --> "1" Driver : driver
    Client --> ClientType : type
    Driver --> DriverStatus : status
    Vehicle --> VehicleStatus : status
    Shipment --> ShipmentStatus : status
    Trip --> TripStatus : status
```

## Слоеста архитектура

```mermaid
classDiagram
    direction TB

    class ControllerLayer {
        <<layer>>
        DashboardController
        ClientController
        DriverController
        VehicleController
        ShipmentController
        TripController
        ReportController
    }

    class ServiceLayer {
        <<layer>>
        ClientService
        DriverService
        VehicleService
        ShipmentService
        TripService
        ReportService
        ExportService
        PriceCalculator
    }

    class RepositoryLayer {
        <<layer>>
        ClientRepository
        DriverRepository
        VehicleRepository
        ShipmentRepository
        TripRepository
    }

    class ModelLayer {
        <<layer>>
        Client
        Driver
        Vehicle
        Shipment
        Trip
    }

    ControllerLayer --> ServiceLayer : използва
    ServiceLayer --> RepositoryLayer : използва
    RepositoryLayer --> ModelLayer : персистира
    ServiceLayer --> ModelLayer : манипулира
```

## Диаграма на статусите на заявка

```mermaid
stateDiagram-v2
    [*] --> NEW : създаване
    NEW --> ASSIGNED : прикачане към курс
    NEW --> REJECTED : отказване
    ASSIGNED --> NEW : премахване от курс
    ASSIGNED --> IN_TRANSIT : старт на курса
    IN_TRANSIT --> DELIVERED : край на курса
    ASSIGNED --> REJECTED : отказване
    DELIVERED --> [*]
    REJECTED --> [*]
```

## Диаграма на статусите на курс

```mermaid
stateDiagram-v2
    [*] --> PLANNED : създаване
    PLANNED --> ACTIVE : старт
    PLANNED --> CANCELLED : отказ
    ACTIVE --> COMPLETED : приключване
    COMPLETED --> [*]
    CANCELLED --> [*]
```
