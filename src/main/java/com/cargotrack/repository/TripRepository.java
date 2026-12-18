package com.cargotrack.repository;

import com.cargotrack.model.Trip;
import com.cargotrack.model.enums.TripStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findByDeletedFalse();

    Optional<Trip> findByIdAndDeletedFalse(Long id);

    List<Trip> findByDeletedFalseAndStatus(TripStatus status);

    List<Trip> findByDeletedFalseAndDriver_Id(Long driverId);

    List<Trip> findByDeletedFalseAndVehicle_Id(Long vehicleId);

    @Query("SELECT t FROM Trip t WHERE t.deleted = false AND t.driver.id = :driverId " +
           "AND t.status IN :activeStatuses " +
           "AND t.departureDate < :arrival AND t.expectedArrival > :departure")
    List<Trip> findOverlappingTripsForDriver(@Param("driverId") Long driverId,
                                             @Param("activeStatuses") List<TripStatus> activeStatuses,
                                             @Param("departure") LocalDateTime departure,
                                             @Param("arrival") LocalDateTime arrival);

    @Query("SELECT t FROM Trip t WHERE t.deleted = false AND t.vehicle.id = :vehicleId " +
           "AND t.status IN :activeStatuses " +
           "AND t.departureDate < :arrival AND t.expectedArrival > :departure")
    List<Trip> findOverlappingTripsForVehicle(@Param("vehicleId") Long vehicleId,
                                              @Param("activeStatuses") List<TripStatus> activeStatuses,
                                              @Param("departure") LocalDateTime departure,
                                              @Param("arrival") LocalDateTime arrival);
}
