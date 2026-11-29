package com.construplan.portero.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.construplan.portero.exception.GateAccessException;
import com.construplan.portero.model.dto.GateScanRequest;
import com.construplan.portero.model.dto.GateScanResponse;
import com.construplan.portero.model.dto.TodayAttendanceSummaryDto;
import com.construplan.portero.service.GateAccessService;

import lombok.RequiredArgsConstructor;

/**
 * Endpoints AJAX internos consumidos por la interfaz web del Portero (con sesión y CSRF).
 * Reutiliza el mismo servicio central que la API móvil iOS.
 */
@RestController
@RequestMapping("/portero/api")
@RequiredArgsConstructor
public class PorteroWebApiController {

    private final GateAccessService gateAccessService;

    @PostMapping("/escanear")
    public ResponseEntity<?> scan(
            @RequestBody GateScanRequest request,
            Authentication authentication) {
        try {
            String username = authentication != null ? authentication.getName() : null;
            GateScanResponse response = gateAccessService.processScan(request, username);
            return ResponseEntity.ok(response);
        } catch (GateAccessException ex) {
            return ResponseEntity.status(ex.getStatus()).body(Map.of(
                    "success", false,
                    "errorCode", ex.getErrorCode(),
                    "message", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "errorCode", "INTERNAL_ERROR",
                    "message", "No se pudo procesar la marcación en portería."));
        }
    }

    @GetMapping("/hoy")
    public ResponseEntity<TodayAttendanceSummaryDto> todayAttendance() {
        return ResponseEntity.ok(gateAccessService.getTodayAttendanceSummary());
    }
}
