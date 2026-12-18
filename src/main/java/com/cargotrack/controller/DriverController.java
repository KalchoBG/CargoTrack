package com.cargotrack.controller;

import com.cargotrack.model.Driver;
import com.cargotrack.model.enums.DriverStatus;
import com.cargotrack.service.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("drivers", driverService.search(q));
        model.addAttribute("q", q);
        return "drivers/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("driver", new Driver());
        model.addAttribute("statuses", DriverStatus.values());
        return "drivers/form";
    }

    @PostMapping
    public String create(@ModelAttribute Driver driver, RedirectAttributes ra) {
        driverService.create(driver);
        ra.addFlashAttribute("successMessage", "Шофьорът е създаден успешно");
        return "redirect:/drivers";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("driver", driverService.findById(id));
        model.addAttribute("statuses", DriverStatus.values());
        return "drivers/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Driver driver,
                         RedirectAttributes ra) {
        driverService.update(id, driver);
        ra.addFlashAttribute("successMessage", "Шофьорът е обновен успешно");
        return "redirect:/drivers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        driverService.delete(id);
        ra.addFlashAttribute("successMessage", "Шофьорът е изтрит");
        return "redirect:/drivers";
    }
}
