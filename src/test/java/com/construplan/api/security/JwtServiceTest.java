package com.construplan.api.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.construplan.admin.model.entity.Usuario;
import com.construplan.model.entity.Rol;
import com.fasterxml.jackson.databind.ObjectMapper;

class JwtServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void generateAndValidateTokenSuccessfully() {
        JwtService jwtService = new JwtService(
                objectMapper,
                "Test-Secret-Key-ConstruPlan2-2026-Strong-Enough!",
                3600_000L);

        Usuario porter = Usuario.builder()
                .id(7)
                .username("portero1")
                .rol(Rol.PORTERO)
                .activo(true)
                .build();

        String token = jwtService.generateToken(porter);

        assertNotNull(token);
        assertEquals("portero1", jwtService.extractUsernameIfValid(token).orElse(null));
        var claims = jwtService.parseAndValidateClaims(token);
        assertTrue(claims.isPresent());
        assertEquals("ROLE_PORTERO", claims.get().get("role"));
        assertEquals(7, ((Number) claims.get().get("uid")).intValue());
    }

    @Test
    void rejectsTamperedTokenSignature() {
        JwtService jwtService = new JwtService(
                objectMapper,
                "Test-Secret-Key-ConstruPlan2-2026-Strong-Enough!",
                3600_000L);

        Usuario porter = Usuario.builder()
                .id(7)
                .username("portero1")
                .rol(Rol.PORTERO)
                .activo(true)
                .build();

        String token = jwtService.generateToken(porter);
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertTrue(jwtService.extractUsernameIfValid(tampered).isEmpty());
    }

    @Test
    void rejectsExpiredToken() {
        JwtService jwtService = new JwtService(
                objectMapper,
                "Test-Secret-Key-ConstruPlan2-2026-Strong-Enough!",
                -5_000L);

        Usuario porter = Usuario.builder()
                .id(7)
                .username("portero1")
                .rol(Rol.PORTERO)
                .activo(true)
                .build();

        String token = jwtService.generateToken(porter);

        assertTrue(jwtService.extractUsernameIfValid(token).isEmpty());
    }
}
