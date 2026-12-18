package com.cargotrack.controller;

import com.cargotrack.model.Vehicle;
import com.cargotrack.model.enums.VehicleStatus;
import com.cargotrack.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("vehicles", vehicleService.findAll());
        return "vehicles/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        model.addAttribute("statuses", VehicleStatus.values());
        return "vehicles/form";
    }

    @PostMapping
    public String create(@ModelAttribute Vehicle vehicle, RedirectAttributes ra) {
        vehicleService.create(vehicle);
        ra.addFlashAttribute("successMessage", "Превозното средство е създадено успешно");
        return "redirect:/vehicles";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("vehicle", vehicleService.findById(id));
        model.addAttribute("statuses", VehicleStatus.values());
        return "vehicles/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Vehicle vehicle,
                         RedirectAttributes ra) {
        vehicleService.update(id, vehicle);
        ra.addFlashAttribute("successMessage", "Превозното средство е обновено успешно");
        return "redirect:/vehicles";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        vehicleService.delete(id);
        ra.addFlashAttribute("successMessage", "Превозното средство е изтрито");
        return "redirect:/vehicles";
    }
}
