package com.construplan.api.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.construplan.admin.model.entity.Usuario;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Servicio JWT HS256 autónomo basado en la librería estándar de Java 21.
 * Se implementa sin dependencias externas adicionales para mantener el proyecto ligero
 * y compatible con clientes móviles iOS (URLSession + Bearer token).
 */
@Service
public class JwtService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_URL_DECODER = Base64.getUrlDecoder();

    private final ObjectMapper objectMapper;
    private final byte[] secretBytes;
    private final long expirationMillis;

    public JwtService(
            ObjectMapper objectMapper,
            @Value("${construplan.jwt.secret:ConstruPlan2-Local-Dev-Jwt-Secret-Key-Change-In-Prod-2026!}") String secret,
            @Value("${construplan.jwt.expiration-ms:43200000}") long expirationMillis) {
        this.objectMapper = objectMapper;
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationMillis = expirationMillis;
    }

    public String generateToken(Usuario user) {
        long issuedAtEpochSeconds = Instant.now().getEpochSecond();
        long expiresAtEpochSeconds = issuedAtEpochSeconds + (expirationMillis / 1000L);

        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", user.getUsername());
        payload.put("uid", user.getId());
        payload.put("role", user.getRol().getAuthority());
        payload.put("iat", issuedAtEpochSeconds);
        payload.put("exp", expiresAtEpochSeconds);

        try {
            String encodedHeader = BASE64_URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(header));
            String encodedPayload = BASE64_URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(payload));
            String signingInput = encodedHeader + "." + encodedPayload;
            String signature = sign(signingInput);
            return signingInput + "." + signature;
        } catch (Exception ex) {
            throw new IllegalStateException("Error al generar token JWT", ex);
        }
    }

    public Optional<String> extractUsernameIfValid(String token) {
        Optional<Map<String, Object>> claims = parseAndValidateClaims(token);
        return claims.map(map -> {
            Object subject = map.get("sub");
            return subject != null ? subject.toString() : null;
        });
    }

    public Optional<Map<String, Object>> parseAndValidateClaims(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }

        try {
            String signingInput = parts[0] + "." + parts[1];
            String expectedSignature = sign(signingInput);
            if (!MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }

            byte[] payloadBytes = BASE64_URL_DECODER.decode(parts[1]);
            Map<String, Object> claims = objectMapper.readValue(payloadBytes, new TypeReference<>() {});

            Object expObj = claims.get("exp");
            if (!(expObj instanceof Number expNumber)) {
                return Optional.empty();
            }
            long nowSeconds = Instant.now().getEpochSecond();
            if (expNumber.longValue() <= nowSeconds) {
                return Optional.empty();
            }

            return Optional.of(claims);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    public long getExpirationSeconds() {
        return Math.max(1L, expirationMillis / 1000L);
    }

    private String sign(String signingInput) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(secretBytes, HMAC_ALGORITHM));
        byte[] rawHmac = mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
        return BASE64_URL_ENCODER.encodeToString(rawHmac);
    }
}
