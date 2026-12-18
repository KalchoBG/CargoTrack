package com.cargotrack.model;

import com.cargotrack.model.enums.DriverStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Шофьор в спедиторската фирма.
 */
@Entity
@Table(name = "drivers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Трите имена са задължителни")
    @Column(nullable = false, length = 150)
    private String fullName;

    @NotBlank(message = "Номерът на шофьорската книжка е задължителен")
    @Column(nullable = false, unique = true, length = 30)
    private String licenseNumber;

    /** Категории, напр. "B, C, CE". */
    @Column(length = 50)
    private String categories;

    @NotNull(message = "Статусът е задължителен")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private DriverStatus status = DriverStatus.FREE;

    /** Логическо изтриване. */
    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;
}
