package com.construplan.portero.config;

import java.util.List;
import java.util.UUID;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.construplan.empleado.model.entity.Empleado;
import com.construplan.empleado.repository.EmpleadoRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Inicializa automáticamente el código QR de empleados preexistentes que aún no lo tengan.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QrCodeBackfillRunner implements CommandLineRunner {

    private final EmpleadoRepository empleadoRepository;

    @Override
    public void run(String... args) {
        try {
            List<Empleado> withoutQr = empleadoRepository.findByCodigoQrIsNull();
            if (withoutQr.isEmpty()) {
                return;
            }
            for (Empleado employee : withoutQr) {
                employee.setCodigoQr(UUID.randomUUID().toString());
                empleadoRepository.save(employee);
            }
            log.info("Backfill QR completado para {} empleados.", withoutQr.size());
        } catch (Exception ex) {
            // Evita bloquear el arranque si la migración SQL aún no ha sido ejecutada
            log.warn("No se pudo ejecutar el backfill de códigos QR al iniciar: {}", ex.getMessage());
        }
    }
}
