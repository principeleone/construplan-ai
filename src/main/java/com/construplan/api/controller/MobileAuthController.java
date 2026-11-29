package com.construplan.api.controller;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.construplan.admin.model.entity.Usuario;
import com.construplan.admin.service.UsuarioService;
import com.construplan.api.dto.ApiLoginRequest;
import com.construplan.api.dto.ApiLoginResponse;
import com.construplan.api.dto.ApiUserDto;
import com.construplan.api.security.JwtService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Puerta de autenticación y diagnóstico para la futura aplicación móvil iOS.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MobileAuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "ConstruPlan2 Mobile API",
                "version", "v1",
                "timestamp", Instant.now().toString()));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<ApiLoginResponse> login(@Valid @RequestBody ApiLoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername().trim(), request.getPassword()));

        Usuario user = usuarioService.obtenerPorUsername(request.getUsername().trim());
        String token = jwtService.generateToken(user);

        ApiLoginResponse response = ApiLoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresInSeconds(jwtService.getExpirationSeconds())
                .user(toUserDto(user))
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/auth/me")
    public ResponseEntity<ApiUserDto> currentUser(Authentication authentication) {
        Usuario user = usuarioService.obtenerPorUsername(authentication.getName());
        return ResponseEntity.ok(toUserDto(user));
    }

    private ApiUserDto toUserDto(Usuario user) {
        return ApiUserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRol().name())
                .roleDescription(user.getRol().getDescripcion())
                .build();
    }
}
