package com.construplan.portero.model.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyAttendanceItemDto {
    private Integer recordId;
    private Integer employeeId;
    private String employeeName;
    private String dni;
    private String category;
    private String entryTime;
    private String exitTime;
    private BigDecimal baseHours;
    private BigDecimal extraHours;
    private String status;
    private boolean hasAssignedTask;
    private String projectName;
    private String taskName;
    private String method;
}
