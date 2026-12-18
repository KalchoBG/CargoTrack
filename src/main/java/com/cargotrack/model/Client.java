package com.cargotrack.model;

import com.cargotrack.model.enums.ClientType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Клиент на спедиторската фирма – физическо или юридическо лице.
 */
@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Името/фирмата е задължително")
    @Column(nullable = false, length = 150)
    private String name;

    @NotBlank(message = "ЕИК/телефонът е задължителен")
    @Column(nullable = false, unique = true, length = 30)
    private String eik;

    @Column(length = 30)
    private String phone;

    @Email(message = "Невалиден имейл адрес")
    @Column(length = 100)
    private String email;

    @NotNull(message = "Типът на клиента е задължителен")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClientType type;

    /** Редовен (лоялен) клиент – ползва отстъпка при калкулация на цена. */
    @Column(nullable = false)
    @Builder.Default
    private boolean loyalCustomer = false;

    /** Логическо изтриване. */
    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;

    @OneToMany(mappedBy = "client", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Shipment> shipments = new ArrayList<>();
}
