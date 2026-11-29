package com.construplan.portero.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/**
 * Excepción de dominio para errores controlados durante el escaneo en portería.
 * Permite devolver códigos de error estandarizados tanto al escáner web como a la app iOS.
 */
@Getter
public class GateAccessException extends RuntimeException {

    private final String errorCode;
    private final HttpStatus status;

    public GateAccessException(String errorCode, HttpStatus status, String message) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }
}
