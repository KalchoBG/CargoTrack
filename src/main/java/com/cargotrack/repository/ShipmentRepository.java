package com.cargotrack.repository;

import com.cargotrack.model.Shipment;
import com.cargotrack.model.enums.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    List<Shipment> findByDeletedFalse();

    Optional<Shipment> findByIdAndDeletedFalse(Long id);

    Optional<Shipment> findByWaybillNumberAndDeletedFalse(String waybillNumber);

    boolean existsByWaybillNumberAndDeletedFalse(String waybillNumber);

    List<Shipment> findByDeletedFalseAndWaybillNumberContainingIgnoreCase(String waybillNumber);

    List<Shipment> findByDeletedFalseAndClient_NameContainingIgnoreCase(String clientName);

    List<Shipment> findByDeletedFalseAndStatus(ShipmentStatus status);

    List<Shipment> findByDeletedFalseAndStatusAndCreatedAtBetween(
            ShipmentStatus status, LocalDateTime from, LocalDateTime to);

    List<Shipment> findByDeletedFalseAndCreatedAtBetween(LocalDateTime from, LocalDateTime to);

    List<Shipment> findByDeletedFalseAndClient_Id(Long clientId);

    List<Shipment> findByDeletedFalseAndClient_IdAndStatus(Long clientId, ShipmentStatus status);

    List<Shipment> findByDeletedFalseAndTripIsNullAndStatus(ShipmentStatus status);

    @Query("SELECT s FROM Shipment s WHERE s.deleted = false AND " +
           "(LOWER(s.waybillNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(s.client.name) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Shipment> searchByWaybillOrClient(@Param("query") String query);
}
