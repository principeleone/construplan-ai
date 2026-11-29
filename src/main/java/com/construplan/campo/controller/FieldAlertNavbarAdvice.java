package com.construplan.campo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.construplan.portero.service.FieldAlertService;

import lombok.RequiredArgsConstructor;

/**
 * Inyecta el contador de alertas pendientes en la barra de navegación del Ingeniero de Campo.
 */
@ControllerAdvice(basePackages = "com.construplan")
@RequiredArgsConstructor
public class FieldAlertNavbarAdvice {

    private final FieldAlertService fieldAlertService;

    @ModelAttribute("alertasCampoPendientes")
    public long populatePendingFieldAlerts(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return 0L;
        }
        boolean isFieldEngineer = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CAMPO".equals(a.getAuthority()));
        if (!isFieldEngineer) {
            return 0L;
        }
        try {
            return fieldAlertService.countPendingAlerts();
        } catch (Exception ignored) {
            // Evita interrumpir vistas si la tabla alerta_campo aún no existe en BD
            return 0L;
        }
    }
}
