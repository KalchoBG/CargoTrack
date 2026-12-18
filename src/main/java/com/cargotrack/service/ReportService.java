package com.cargotrack.service;

import com.cargotrack.model.Client;
import com.cargotrack.model.Shipment;
import com.cargotrack.model.Trip;
import com.cargotrack.model.Vehicle;
import com.cargotrack.model.enums.ShipmentStatus;
import com.cargotrack.model.enums.TripStatus;
import com.cargotrack.repository.ClientRepository;
import com.cargotrack.repository.ShipmentRepository;
import com.cargotrack.repository.TripRepository;
import com.cargotrack.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Справки:
 * – Натовареност на автопарка (процент заетост по тегло/обем)
 * – Приходи по клиент (сума на доставените заявки)
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final VehicleRepository vehicleRepository;
    private final TripRepository tripRepository;
    private final ClientRepository clientRepository;
    private final ShipmentRepository shipmentRepository;
    private final PriceCalculator priceCalculator;

    /** Ред от справка „Натовареност на автопарка“. */
    public record FleetUtilizationRow(
            Long vehicleId,
            String registrationNumber,
            double maxWeightKg,
            double maxVolumeM3,
            double usedWeightKg,
            double usedVolumeM3,
            double weightPercent,
            double volumePercent,
            int activeTrips) {}

    /** Ред от справка „Приходи по клиент“. */
    public record RevenuePerClientRow(
            Long clientId,
            String clientName,
            long deliveredCount,
            double totalRevenue) {}

    /**
     * Справка „Натовареност на автопарка“ – за всяко превозно средство
     * изчислява заетостта от активните (планирани/активни) курсове.
     */
    public List<FleetUtilizationRow> fleetUtilization() {
        List<FleetUtilizationRow> rows = new ArrayList<>();
        List<Vehicle> vehicles = vehicleRepository.findByDeletedFalse();
        List<Trip> activeTrips = tripRepository.findByDeletedFalseAndStatus(TripStatus.ACTIVE);
        List<Trip> plannedTrips = tripRepository.findByDeletedFalseAndStatus(TripStatus.PLANNED);

        List<Trip> allActive = new ArrayList<>();
        allActive.addAll(activeTrips);
        allActive.addAll(plannedTrips);

        for (Vehicle v : vehicles) {
            double usedWeight = 0;
            double usedVolume = 0;
            int tripCount = 0;

            for (Trip t : allActive) {
                if (t.getVehicle() != null && t.getVehicle().getId().equals(v.getId())) {
                    usedWeight += t.getTotalWeightKg();
                    usedVolume += t.getTotalVolumeM3();
                    tripCount++;
                }
            }

            double weightPct = v.getMaxWeightKg() > 0 ? (usedWeight / v.getMaxWeightKg()) * 100 : 0;
            double volumePct = v.getMaxVolumeM3() > 0 ? (usedVolume / v.getMaxVolumeM3()) * 100 : 0;

            rows.add(new FleetUtilizationRow(
                    v.getId(),
                    v.getRegistrationNumber(),
                    v.getMaxWeightKg(),
                    v.getMaxVolumeM3(),
                    round2(usedWeight),
                    round2(usedVolume),
                    round2(weightPct),
                    round2(volumePct),
                    tripCount));
        }
        return rows;
    }

    /**
     * Справка „Приходи по клиент“ – сума от цените на доставените заявки
     * за всеки клиент.
     */
    public List<RevenuePerClientRow> revenuePerClient() {
        List<RevenuePerClientRow> rows = new ArrayList<>();
        List<Client> clients = clientRepository.findByDeletedFalse();

        for (Client c : clients) {
            List<Shipment> delivered = shipmentRepository
                    .findByDeletedFalseAndClient_IdAndStatus(c.getId(), ShipmentStatus.DELIVERED);

            double total = delivered.stream()
                    .mapToDouble(priceCalculator::calculatePrice)
                    .sum();

            if (!delivered.isEmpty()) {
                rows.add(new RevenuePerClientRow(
                        c.getId(),
                        c.getName(),
                        delivered.size(),
                        round2(total)));
            }
        }

        rows.sort((a, b) -> Double.compare(b.totalRevenue(), a.totalRevenue()));
        return rows;
    }

    /** Обща статистика за таблото. */
    public DashboardStats dashboardStats() {
        long totalShipments = shipmentRepository.findByDeletedFalse().size();
        long newShipments = shipmentRepository.findByDeletedFalseAndStatus(ShipmentStatus.NEW).size();
        long inTransit = shipmentRepository.findByDeletedFalseAndStatus(ShipmentStatus.IN_TRANSIT).size();
        long delivered = shipmentRepository.findByDeletedFalseAndStatus(ShipmentStatus.DELIVERED).size();
        long activeTrips = tripRepository.findByDeletedFalseAndStatus(TripStatus.ACTIVE).size();
        long availableVehicles = vehicleRepository.findByDeletedFalse()
                .stream().filter(v -> v.getStatus() == com.cargotrack.model.enums.VehicleStatus.AVAILABLE).count();

        double totalRevenue = shipmentRepository
                .findByDeletedFalseAndStatus(ShipmentStatus.DELIVERED)
                .stream().mapToDouble(priceCalculator::calculatePrice).sum();

        return new DashboardStats(totalShipments, newShipments, inTransit,
                delivered, activeTrips, availableVehicles, round2(totalRevenue));
    }

    public record DashboardStats(
            long totalShipments, long newShipments, long inTransit,
            long delivered, long activeTrips, long availableVehicles,
            double totalRevenue) {}

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
