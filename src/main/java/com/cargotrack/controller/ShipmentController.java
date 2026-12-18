package com.cargotrack.controller;

import com.cargotrack.model.Shipment;
import com.cargotrack.model.enums.ShipmentStatus;
import com.cargotrack.service.ClientService;
import com.cargotrack.service.ExportService;
import com.cargotrack.service.PriceCalculator;
import com.cargotrack.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;
    private final ClientService clientService;
    private final PriceCalculator priceCalculator;
    private final ExportService exportService;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) ShipmentStatus status,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model model) {

        List<Shipment> shipments;
        if (q != null && !q.isBlank()) {
            shipments = shipmentService.search(q);
        } else {
            LocalDateTime fromDt = from != null ? from.atStartOfDay() : null;
            LocalDateTime toDt = to != null ? to.atTime(23, 59, 59) : null;
            shipments = shipmentService.filter(status, fromDt, toDt);
        }

        model.addAttribute("shipments", shipments);
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("statuses", ShipmentStatus.values());
        model.addAttribute("priceCalc", priceCalculator);
        return "shipments/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("shipment", new Shipment());
        model.addAttribute("clients", clientService.findAll());
        return "shipments/form";
    }

    @PostMapping
    public String create(@ModelAttribute Shipment shipment,
                         @RequestParam Long clientId,
                         RedirectAttributes ra) {
        shipmentService.create(shipment, clientId);
        ra.addFlashAttribute("successMessage", "Заявката е създадена успешно");
        return "redirect:/shipments";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Shipment shipment = shipmentService.findById(id);
        model.addAttribute("shipment", shipment);
        model.addAttribute("breakdown", priceCalculator.getBreakdown(shipment));
        return "shipments/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("shipment", shipmentService.findById(id));
        model.addAttribute("clients", clientService.findAll());
        return "shipments/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Shipment shipment,
                         RedirectAttributes ra) {
        shipmentService.update(id, shipment);
        ra.addFlashAttribute("successMessage", "Заявката е обновена успешно");
        return "redirect:/shipments";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes ra) {
        shipmentService.reject(id);
        ra.addFlashAttribute("successMessage", "Заявката е отказана");
        return "redirect:/shipments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        shipmentService.delete(id);
        ra.addFlashAttribute("successMessage", "Заявката е изтрита");
        return "redirect:/shipments";
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv(@RequestParam(required = false) String q,
                                            @RequestParam(required = false) ShipmentStatus status) {
        List<Shipment> shipments = (q != null && !q.isBlank())
                ? shipmentService.search(q)
                : shipmentService.filter(status, null, null);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=shipments.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(exportService.shipmentsToCsv(shipments, priceCalculator));
    }

    @GetMapping("/export/txt")
    public ResponseEntity<byte[]> exportTxt(@RequestParam(required = false) String q,
                                            @RequestParam(required = false) ShipmentStatus status) {
        List<Shipment> shipments = (q != null && !q.isBlank())
                ? shipmentService.search(q)
                : shipmentService.filter(status, null, null);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=shipments.txt")
                .contentType(MediaType.parseMediaType("text/plain; charset=UTF-8"))
                .body(exportService.shipmentsToTxt(shipments, priceCalculator));
    }
}
