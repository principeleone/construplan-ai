package com.construplan.portero.service;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.repository.EmpleadoRepository;
import com.construplan.portero.exception.GateAccessException;

import lombok.RequiredArgsConstructor;

/**
 * Gestiona el formato y ciclo de vida de los tokens QR de fotocheck de empleados.
 */
@Service
@RequiredArgsConstructor
public class QrCodeService {

    public static final String QR_PREFIX = "CP2:";

    private final EmpleadoRepository empleadoRepository;

    /**
     * Extrae el token interno a partir del texto leído por la cámara web o iOS.
     * Acepta el formato oficial "CP2:<uuid>" y también "<uuid>" plano para tolerancia manual.
     */
    public String extractToken(String rawPayload) {
        if (rawPayload == null || rawPayload.trim().isEmpty()) {
            throw new GateAccessException("INVALID_QR", HttpStatus.BAD_REQUEST, "El código QR está vacío.");
        }

        String trimmed = rawPayload.trim();
        if (trimmed.startsWith(QR_PREFIX)) {
            String token = trimmed.substring(QR_PREFIX.length()).trim();
            if (token.isEmpty()) {
                throw new GateAccessException("INVALID_QR", HttpStatus.BAD_REQUEST, "El código QR no contiene identificador válido.");
            }
            return token;
        }

        return trimmed;
    }

    /**
     * Construye el contenido completo que debe codificarse en la imagen QR.
     */
    public String buildPayload(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return QR_PREFIX + token.trim();
    }

    /**
     * Garantiza que el empleado cuente con un código QR persistido antes de mostrarlo o imprimirlo.
     */
    @Transactional
    public Empleado ensureEmployeeQrCode(Empleado employee) {
        if (employee.getCodigoQr() != null && !employee.getCodigoQr().isBlank()) {
            return employee;
        }
        employee.setCodigoQr(UUID.randomUUID().toString());
        return empleadoRepository.save(employee);
    }

    /**
     * Invalida el fotocheck anterior generando un nuevo token único para el empleado.
     */
    @Transactional
    public Empleado regenerateQrCode(int employeeId) {
        Empleado employee = empleadoRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalStateException("Empleado no encontrado"));
        employee.setCodigoQr(UUID.randomUUID().toString());
        return empleadoRepository.save(employee);
    }
}
