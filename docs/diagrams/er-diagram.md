# ER Диаграма – CargoTrack

## Мерmaid диаграма

```mermaid
erDiagram
    CLIENT ||--o{ SHIPMENT : "прави"
    TRIP ||--o{ SHIPMENT : "съдържа"
    VEHICLE ||--o{ TRIP : "изпълнява"
    DRIVER ||--o{ TRIP : "управлява"

    CLIENT {
        bigint id PK
        varchar name "Име/Фирма"
        varchar eik UK "ЕИК"
        varchar phone
        varchar email
        varchar type "PRIVATE/COMPANY"
        boolean loyal_customer "Отстъпка 10%"
        boolean deleted
    }

    DRIVER {
        bigint id PK
        varchar full_name "Три имена"
        varchar license_number UK
        varchar categories "B,C,CE"
        varchar status "FREE/ON_TRIP/ON_LEAVE"
        boolean deleted
    }

    VEHICLE {
        bigint id PK
        varchar registration_number UK
        double max_weight_kg
        double max_volume_m3
        double fuel_consumption_per100km
        varchar status "AVAILABLE/ON_TRIP/IN_REPAIR/RETIRED"
        boolean deleted
    }

    SHIPMENT {
        bigint id PK
        varchar waybill_number UK "Товарителница"
        bigint client_id FK
        bigint trip_id FK "nullable"
        varchar origin_city
        varchar destination_city
        double distance_km
        double weight_kg
        double volume_m3
        double base_price_per_km
        varchar status "NEW/ASSIGNED/IN_TRANSIT/DELIVERED/REJECTED"
        datetime created_at
        boolean deleted
    }

    TRIP {
        bigint id PK
        bigint vehicle_id FK
        bigint driver_id FK
        datetime departure_date
        datetime expected_arrival
        varchar status "PLANNED/ACTIVE/COMPLETED/CANCELLED"
        boolean deleted
    }
```

## Описание на връзките

| Връзка | Тип | Описание |
|--------|-----|----------|
| Client → Shipment | 1:N | Един клиент може да има много заявки |
| Trip → Shipment | 1:N | Един курс съдържа много заявки; заявката принадлежи на max 1 курс |
| Vehicle → Trip | 1:N | Едно ПС може да изпълни много курсове (в различни периоди) |
| Driver → Trip | 1:N | Един шофьор може да изпълни много курсове (в различни периоди) |

## Ограничения (constraints)

- `clients.eik` – UNIQUE
- `drivers.license_number` – UNIQUE
- `vehicles.registration_number` – UNIQUE
- `shipments.waybill_number` – UNIQUE
- Всички таблици имат `deleted` flag за логическо изтриване
