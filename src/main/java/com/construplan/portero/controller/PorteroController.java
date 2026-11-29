package com.construplan.portero.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.construplan.portero.service.GateAccessService;

import lombok.RequiredArgsConstructor;

/**
 * Controlador de vistas web para el rol Portero (escáner QR y monitor diario de garita).
 */
@Controller
@RequestMapping("/portero")
@RequiredArgsConstructor
public class PorteroController {

    private final GateAccessService gateAccessService;

    @GetMapping({"", "/", "/escaner"})
    public String showScanner(Authentication authentication, Model model) {
        model.addAttribute("summary", gateAccessService.getTodayAttendanceSummary());
        model.addAttribute("porterUsername", authentication != null ? authentication.getName() : "");
        model.addAttribute("active", "escaner");
        return "portero/escaner";
    }

    @GetMapping("/asistencia-hoy")
    public String showTodayAttendance(Model model) {
        model.addAttribute("summary", gateAccessService.getTodayAttendanceSummary());
        model.addAttribute("active", "asistencia");
        return "portero/asistencia-hoy";
    }
}
