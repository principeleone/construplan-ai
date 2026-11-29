package com.construplan.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.construplan.portero.model.dto.FieldAlertDto;
import com.construplan.portero.service.FieldAlertService;

import lombok.RequiredArgsConstructor;

/**
 * Endpoints móviles v1 para que el Ingeniero de Campo consulte y atienda alertas de portería.
 */
@RestController
@RequestMapping("/api/v1/campo/alerts")
@RequiredArgsConstructor
public class CampoMobileApiController {

    private final FieldAlertService fieldAlertService;

    @GetMapping("/pending")
    public ResponseEntity<List<FieldAlertDto>> listPending() {
        return ResponseEntity.ok(fieldAlertService.getPendingAlertDtos());
    }

    @PostMapping("/{id}/attend")
    public ResponseEntity<FieldAlertDto> attend(
            @PathVariable int id,
            Authentication authentication) {
        return ResponseEntity.ok(fieldAlertService.markAsAttended(id, authentication.getName()));
    }
}
