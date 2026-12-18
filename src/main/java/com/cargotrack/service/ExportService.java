package com.cargotrack.service;

import com.cargotrack.model.Shipment;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Експорт на справки в CSV и TXT формат.
 */
@Service
public class ExportService {

    /** Експортира списък от заявки в CSV формат. */
    public byte[] shipmentsToCsv(List<Shipment> shipments, PriceCalculator calc) {
        StringBuilder sb = new StringBuilder();
        // BOM за правилно отваряне на кирилица в Excel
        sb.append("\uFEFF");
        sb.append("Номер товарителница;Клиент;От град;До град;Разстояние км;")
          .append("Тегло кг;Обем м3;Статус;Цена лв\n");

        for (Shipment s : shipments) {
            sb.append(escape(s.getWaybillNumber())).append(";")
              .append(escape(s.getClient() != null ? s.getClient().getName() : "")).append(";")
              .append(escape(s.getOriginCity())).append(";")
              .append(escape(s.getDestinationCity())).append(";")
              .append(s.getDistanceKm()).append(";")
              .append(s.getWeightKg()).append(";")
              .append(s.getVolumeM3()).append(";")
              .append(escape(s.getStatus().getDisplayName())).append(";")
              .append(calc.calculatePrice(s)).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Експортира списък от заявки в TXT формат (четим текст). */
    public byte[] shipmentsToTxt(List<Shipment> shipments, PriceCalculator calc) {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("  CargoTrack – Справка за заявки\n");
        sb.append("==========================================\n\n");

        for (Shipment s : shipments) {
            sb.append(String.format(
                    "Товарителница: %s\n  Клиент:    %s\n  Маршрут:   %s → %s (%s км)\n"
                    + "  Тегло:     %s кг, Обем: %s м³\n  Статус:     %s\n  Цена:       %.2f лв\n%n",
                    s.getWaybillNumber(),
                    s.getClient() != null ? s.getClient().getName() : "-",
                    s.getOriginCity(), s.getDestinationCity(), s.getDistanceKm(),
                    s.getWeightKg(), s.getVolumeM3(),
                    s.getStatus().getDisplayName(),
                    calc.calculatePrice(s)));
        }
        sb.append("------------------------------------------\n");
        sb.append("Общо заявки: ").append(shipments.size()).append("\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Експортира произволни редове (list of string arrays) в CSV. */
    public byte[] rowsToCsv(String[] headers, List<String[]> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("\uFEFF");
        sb.append(String.join(";", headers)).append("\n");
        for (String[] row : rows) {
            sb.append(String.join(";", row)).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escape(String value) {
        if (value == null) return "";
        if (value.contains(";") || value.contains("\n") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
