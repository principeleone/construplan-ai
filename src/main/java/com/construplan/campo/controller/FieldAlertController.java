package com.construplan.campo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.construplan.portero.model.entity.FieldAlert;
import com.construplan.portero.service.FieldAlertService;

import lombok.RequiredArgsConstructor;

/**
 * Controlador web para que el Ingeniero de Campo consulte y atienda
 * las alertas de empleados que ingresaron en portería sin tarea asignada.
 */
@Controller
@RequestMapping("/campo/alertas")
@RequiredArgsConstructor
public class FieldAlertController {

    private final FieldAlertService fieldAlertService;

    @GetMapping
    public String listAlerts(
            @RequestParam(value = "filtro", required = false, defaultValue = "pendientes") String filter,
            Model model) {
        List<FieldAlert> alerts = "todas".equalsIgnoreCase(filter)
                ? fieldAlertService.getAllAlerts()
                : fieldAlertService.getPendingAlerts();

        model.addAttribute("alertas", alerts);
        model.addAttribute("filtro", filter);
        model.addAttribute("totalPendientes", fieldAlertService.countPendingAlerts());
        model.addAttribute("active", "alertas");
        return "campo/alertas";
    }

    @PostMapping("/{id}/atender")
    public String markAttended(
            @PathVariable int id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            String username = authentication != null ? authentication.getName() : null;
            fieldAlertService.markAsAttended(id, username);
            redirectAttributes.addFlashAttribute("mensajeExito", "Alerta #" + id + " marcada como atendida.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/campo/alertas";
    }

    @GetMapping("/pendientes-count")
    @ResponseBody
    public Map<String, Long> pendingCount() {
        return Map.of("pendingCount", fieldAlertService.countPendingAlerts());
    }
}
