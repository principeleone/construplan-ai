package com.construplan.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.construplan.portero.model.dto.GateScanRequest;
import com.construplan.portero.model.dto.GateScanResponse;
import com.construplan.portero.model.dto.TodayAttendanceSummaryDto;
import com.construplan.portero.service.GateAccessService;

import lombok.RequiredArgsConstructor;

/**
 * Endpoints móviles v1 para el control de ingreso y salida por QR en iOS.
 */
@RestController
@RequestMapping("/api/v1/portero")
@RequiredArgsConstructor
public class PorteroMobileApiController {

    private final GateAccessService gateAccessService;

    @PostMapping("/scan")
    public ResponseEntity<GateScanResponse> scan(
            @RequestBody GateScanRequest request,
            Authentication authentication) {
        if (request.getSource() == null || request.getSource().isBlank()) {
            request.setSource("IOS_QR");
        }
        return ResponseEntity.ok(gateAccessService.processScan(request, authentication.getName()));
    }

    @GetMapping("/attendance/today")
    public ResponseEntity<TodayAttendanceSummaryDto> todayAttendance() {
        return ResponseEntity.ok(gateAccessService.getTodayAttendanceSummary());
    }
}
