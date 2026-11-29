package com.construplan.portero.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Petición unificada de marcación en portería (desde escáner web o app iOS).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GateScanRequest {
    private String qrCode;
    private String dni;
    private String mode;
    private String source;
    private String deviceId;
}
