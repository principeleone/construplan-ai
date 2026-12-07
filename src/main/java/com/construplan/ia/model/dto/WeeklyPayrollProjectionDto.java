package com.construplan.ia.model.dto;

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
public class WeeklyPayrollProjectionDto {
    private LocalDate weekStart;
    private LocalDate weekEnd;
    private int elapsedWorkDays;
    private int totalWorkDays;
    private int activeEmployeesWithRecords;
    private BigDecimal accumulatedBaseHours;
    private BigDecimal accumulatedExtraHours;
    private BigDecimal projectedExtraHours;
    private BigDecimal accumulatedCostToDate;
    private BigDecimal projectedWeeklyCost;
    private BigDecimal historicalWeeklyAverage;
    private double variationPercentage;
    private String trendLabel;
}
