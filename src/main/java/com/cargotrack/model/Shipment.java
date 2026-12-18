package com.cargotrack.model;

import com.cargotrack.model.enums.ShipmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Заявка / товарителница за превоз на товар.
 */
@Entity
@Table(name = "shipments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Уникален номер на товарителницата. */
    @NotBlank(message = "Номерът на товарителницата е задължителен")
    @Column(nullable = false, unique = true, length = 40)
    private String waybillNumber;

    @NotNull(message = "Клиентът е задължителен")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @NotBlank(message = "Градът на тръгване е задължителен")
    @Column(nullable = false, length = 100)
    private String originCity;

    @NotBlank(message = "Градът на пристигане е задължителен")
    @Column(nullable = false, length = 100)
    private String destinationCity;

    @NotNull(message = "Разстоянието е задължително")
    @Positive(message = "Разстоянието трябва да е положително число")
    @Column(nullable = false)
    private Double distanceKm;

    @NotNull(message = "Теглото е задължително")
    @Positive(message = "Теглото трябва да е положително число")
    @Column(nullable = false)
    private Double weightKg;

    @NotNull(message = "Обемът е задължителен")
    @Positive(message = "Обемът трябва да е положително число")
    @Column(nullable = false)
    private Double volumeM3;

    /** Базова цена на километър в лева. */
    @NotNull(message = "Базовата цена на км е задължителна")
    @Positive(message = "Базовата цена трябва да е положително число")
    @Column(nullable = false)
    private Double basePricePerKm;

    @NotNull(message = "Статусът е задължителен")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ShipmentStatus status = ShipmentStatus.NEW;

    /** Курсът, към който е разпределена заявката (null ако все още не е разпределена). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Логическо изтриване. */
    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;
}
