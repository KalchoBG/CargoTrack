package com.cargotrack.repository;

import com.cargotrack.model.Driver;
import com.cargotrack.model.enums.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    List<Driver> findByDeletedFalse();

    Optional<Driver> findByIdAndDeletedFalse(Long id);

    Optional<Driver> findByLicenseNumberAndDeletedFalse(String licenseNumber);

    List<Driver> findByDeletedFalseAndStatus(DriverStatus status);

    /** Свободни шофьори (за разпределяне към курс). */
    List<Driver> findByDeletedFalseAndStatusOrderByFullNameAsc(DriverStatus status);

    List<Driver> findByDeletedFalseAndFullNameContainingIgnoreCase(String fullName);

    boolean existsByLicenseNumberAndDeletedFalse(String licenseNumber);
}
