package com.cargotrack.model;

import com.cargotrack.model.enums.VehicleStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * Превозно средство (камион) на спедиторската фирма.
 */
@Entity
@Table(name = "vehicles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Регистрационният номер е задължителен")
    @Column(nullable = false, unique = true, length = 20)
    private String registrationNumber;

    /** Максимална товароносимост в килограми. */
    @NotNull(message = "Товароносимостта е задължителна")
    @Positive(message = "Товароносимостта трябва да е положително число")
    @Column(nullable = false)
    private Double maxWeightKg;

    /** Максимален обем на товарното пространство в кубически метри. */
    @NotNull(message = "Обемът е задължителен")
    @Positive(message = "Обемът трябва да е положително число")
    @Column(nullable = false)
    private Double maxVolumeM3;

    /** Разход на гориво в литри на 100 км. */
    @NotNull(message = "Разходът на гориво е задължителен")
    @Positive(message = "Разходът трябва да е положително число")
    @Column(nullable = false)
    private Double fuelConsumptionPer100Km;

    @NotNull(message = "Статусът е задължителен")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    /** Логическо изтриване. */
    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;
}
