package com.cargotrack.controller;

import com.cargotrack.model.Trip;
import com.cargotrack.model.enums.TripStatus;
import com.cargotrack.service.DriverService;
import com.cargotrack.service.ShipmentService;
import com.cargotrack.service.TripService;
import com.cargotrack.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;
    private final ShipmentService shipmentService;
    private final DriverService driverService;
    private final VehicleService vehicleService;

    @GetMapping
    public String list(@RequestParam(required = false) TripStatus status, Model model) {
        model.addAttribute("trips", status != null
                ? tripService.findByStatus(status)
                : tripService.findAll());
        model.addAttribute("status", status);
        model.addAttribute("statuses", TripStatus.values());
        return "trips/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("drivers", driverService.findAvailable());
        model.addAttribute("vehicles", vehicleService.findAvailable());
        return "trips/form";
    }

    @PostMapping
    public String create(@RequestParam Long vehicleId,
                         @RequestParam Long driverId,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departure,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime arrival,
                         RedirectAttributes ra) {
        Trip trip = tripService.create(vehicleId, driverId, departure, arrival);
        ra.addFlashAttribute("successMessage", "Курс #" + trip.getId() + " е създаден");
        return "redirect:/trips/" + trip.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Trip trip = tripService.findById(id);
        model.addAttribute("trip", trip);
        model.addAttribute("availableShipments", shipmentService.findUnassigned());
        return "trips/detail";
    }

    @PostMapping("/{id}/shipments")
    public String addShipment(@PathVariable Long id,
                              @RequestParam Long shipmentId,
                              RedirectAttributes ra) {
        tripService.addShipment(id, shipmentId);
        ra.addFlashAttribute("successMessage", "Заявката е прикачена към курса");
        return "redirect:/trips/" + id;
    }

    @PostMapping("/{id}/shipments/{shipmentId}/remove")
    public String removeShipment(@PathVariable Long id,
                                 @PathVariable Long shipmentId,
                                 RedirectAttributes ra) {
        tripService.removeShipment(id, shipmentId);
        ra.addFlashAttribute("successMessage", "Заявката е премахната от курса");
        return "redirect:/trips/" + id;
    }

    @PostMapping("/{id}/start")
    public String start(@PathVariable Long id, RedirectAttributes ra) {
        tripService.startTrip(id);
        ra.addFlashAttribute("successMessage", "Курсът е стартиран – заявките са в транзит");
        return "redirect:/trips/" + id;
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id, RedirectAttributes ra) {
        tripService.completeTrip(id);
        ra.addFlashAttribute("successMessage", "Курсът е приключен – заявките са доставени");
        return "redirect:/trips/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes ra) {
        tripService.cancelTrip(id);
        ra.addFlashAttribute("successMessage", "Курсът е отказан");
        return "redirect:/trips";
    }
}
