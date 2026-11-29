package com.construplan.portero.model.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldAlertDto {
    private Integer id;
    private Integer employeeId;
    private String employeeName;
    private String employeeDni;
    private Integer recordId;
    private LocalDate date;
    private LocalDateTime createdAt;
    private String reportedBy;
    private String message;
    private String status;
}
