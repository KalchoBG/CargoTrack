package com.cargotrack.controller;

import com.cargotrack.model.Client;
import com.cargotrack.model.enums.ClientType;
import com.cargotrack.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("clients", clientService.search(q));
        model.addAttribute("q", q);
        return "clients/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("client", new Client());
        model.addAttribute("types", ClientType.values());
        return "clients/form";
    }

    @PostMapping
    public String create(@ModelAttribute Client client, RedirectAttributes ra) {
        clientService.create(client);
        ra.addFlashAttribute("successMessage", "Клиентът е създаден успешно");
        return "redirect:/clients";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("client", clientService.findById(id));
        model.addAttribute("types", ClientType.values());
        return "clients/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Client client,
                         RedirectAttributes ra) {
        clientService.update(id, client);
        ra.addFlashAttribute("successMessage", "Клиентът е обновен успешно");
        return "redirect:/clients";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        clientService.delete(id);
        ra.addFlashAttribute("successMessage", "Клиентът е изтрит");
        return "redirect:/clients";
    }
}
