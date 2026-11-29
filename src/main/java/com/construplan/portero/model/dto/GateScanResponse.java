package com.construplan.portero.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GateScanResponse {
    private boolean success;
    private String action;
    private Integer recordId;
    private String timestamp;
    private LocalDate date;
    private GateEmployeeSummaryDto employee;
    private boolean hasAssignedTask;
    private String projectName;
    private String taskName;
    private BigDecimal baseHours;
    private BigDecimal extraHours;
    private boolean alertSentToFieldEngineer;
    private String message;
    private String warningMessage;
}
