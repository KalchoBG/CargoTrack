package com.cargotrack.repository;

import com.cargotrack.model.Vehicle;
import com.cargotrack.model.enums.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByDeletedFalse();

    Optional<Vehicle> findByIdAndDeletedFalse(Long id);

    Optional<Vehicle> findByRegistrationNumberAndDeletedFalse(String registrationNumber);

    List<Vehicle> findByDeletedFalseAndStatus(VehicleStatus status);

    /** Налични превозни средства (за разпределяне към курс). */
    List<Vehicle> findByDeletedFalseAndStatusOrderByRegistrationNumberAsc(VehicleStatus status);

    boolean existsByRegistrationNumberAndDeletedFalse(String registrationNumber);
}
