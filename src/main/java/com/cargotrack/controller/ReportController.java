package com.cargotrack.controller;

import com.cargotrack.service.ExportService;
import com.cargotrack.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final ExportService exportService;

    @GetMapping
    public String index() {
        return "reports/index";
    }

    @GetMapping("/fleet")
    public String fleet(Model model) {
        model.addAttribute("rows", reportService.fleetUtilization());
        return "reports/fleet";
    }

    @GetMapping("/revenue")
    public String revenue(Model model) {
        model.addAttribute("rows", reportService.revenuePerClient());
        return "reports/revenue";
    }

    @GetMapping("/fleet/export")
    public ResponseEntity<byte[]> exportFleet() {
        var rows = reportService.fleetUtilization();

        String[] headers = {"Рег. номер", "Макс тегло кг", "Макс обем м3",
                "Заето тегло кг", "Зает обем м3", "Заетост тегло %", "Заетост обем %", "Активни курсове"};

        List<String[]> data = rows.stream()
                .map(r -> new String[]{
                        r.registrationNumber(),
                        String.valueOf(r.maxWeightKg()),
                        String.valueOf(r.maxVolumeM3()),
                        String.valueOf(r.usedWeightKg()),
                        String.valueOf(r.usedVolumeM3()),
                        String.valueOf(r.weightPercent()),
                        String.valueOf(r.volumePercent()),
                        String.valueOf(r.activeTrips())
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=fleet-utilization.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(exportService.rowsToCsv(headers, data));
    }

    @GetMapping("/revenue/export")
    public ResponseEntity<byte[]> exportRevenue() {
        var rows = reportService.revenuePerClient();

        String[] headers = {"Клиент", "Доставени заявки", "Приходи лв"};

        List<String[]> data = rows.stream()
                .map(r -> new String[]{
                        r.clientName(),
                        String.valueOf(r.deliveredCount()),
                        String.valueOf(r.totalRevenue())
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=revenue-per-client.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(exportService.rowsToCsv(headers, data));
    }
}
