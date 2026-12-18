package com.cargotrack.repository;

import com.cargotrack.model.Client;
import com.cargotrack.model.enums.ClientType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    /** Всички не-изтрити клиенти. */
    List<Client> findByDeletedFalse();

    Optional<Client> findByIdAndDeletedFalse(Long id);

    Optional<Client> findByEikAndDeletedFalse(String eik);

    /** Търсене по име/фирма или ЕИК (case-insensitive). */
    List<Client> findByDeletedFalseAndNameContainingIgnoreCaseOrDeletedFalseAndEikContainingIgnoreCase(
            String name, String eik);

    List<Client> findByDeletedFalseAndType(ClientType type);

    List<Client> findByDeletedFalseAndLoyalCustomerTrue();

    boolean existsByEikAndDeletedFalse(String eik);
}
