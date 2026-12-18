package com.cargotrack.model;

import com.cargotrack.model.enums.ShipmentStatus;
import com.cargotrack.model.enums.TripStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Курс / маршрут – съвкупност от заявки, изпълнявани от един шофьор
 * с едно превозно средство.
 */
@Entity
@Table(name = "trips")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Превозното средство е задължително")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @NotNull(message = "Шофьорът е задължителен")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @OneToMany(mappedBy = "trip", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Shipment> shipments = new ArrayList<>();

    @NotNull(message = "Датата на тръгване е задължителна")
    @Column(nullable = false)
    private LocalDateTime departureDate;

    @NotNull(message = "Очакваното пристигане е задължително")
    @Column(nullable = false)
    private LocalDateTime expectedArrival;

    @NotNull(message = "Статусът е задължителен")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TripStatus status = TripStatus.PLANNED;

    /** Логическо изтриване. */
    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;

    // ----- Помощни методи за натоварването -----

    /** Общо тегло на всички прикачени (неотказани) заявки в кг. */
    public double getTotalWeightKg() {
        return shipments.stream()
                .filter(s -> s.getStatus() != ShipmentStatus.REJECTED)
                .mapToDouble(Shipment::getWeightKg)
                .sum();
    }

    /** Общ обем на всички прикачени (неотказани) заявки в м³. */
    public double getTotalVolumeM3() {
        return shipments.stream()
                .filter(s -> s.getStatus() != ShipmentStatus.REJECTED)
                .mapToDouble(Shipment::getVolumeM3)
                .sum();
    }

    /** Процент заетост по тегло (0–100). */
    public double getWeightUtilizationPercent() {
        if (vehicle == null || vehicle.getMaxWeightKg() == null || vehicle.getMaxWeightKg() <= 0) {
            return 0;
        }
        return getTotalWeightKg() / vehicle.getMaxWeightKg() * 100.0;
    }

    /** Процент заетост по обем (0–100). */
    public double getVolumeUtilizationPercent() {
        if (vehicle == null || vehicle.getMaxVolumeM3() == null || vehicle.getMaxVolumeM3() <= 0) {
            return 0;
        }
        return getTotalVolumeM3() / vehicle.getMaxVolumeM3() * 100.0;
    }

    /** Продължителност на курса в часове (между тръгване и очаквано пристигане). */
    public long getDurationHours() {
        if (departureDate == null || expectedArrival == null) {
            return 0;
        }
        return java.time.Duration.between(departureDate, expectedArrival).toHours();
    }
}
