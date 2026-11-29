package com.construplan.ia.model.dto;

import java.time.LocalDate;

import com.construplan.ia.model.AnomalyCategory;
import com.construplan.ia.model.AnomalySeverity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnomalyFindingDto {
    private String code;
    private String targetType;
    private Integer targetId;
    private Integer employeeId;
    private String employeeName;
    private String employeeDni;
    private String projectName;
    private LocalDate date;
    private AnomalyCategory category;
    private AnomalySeverity severity;
    private String title;
    private String detail;
    private String metricValue;
    private Double zScore;
    private String recommendedAction;
}
