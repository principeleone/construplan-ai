package com.construplan.ia.model.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnomalyAuditReportDto {
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalRecordsAnalyzed;
    private int totalPayrollsAnalyzed;
    private long highCount;
    private long mediumCount;
    private long lowCount;
    private boolean aiGenerated;
    private String aiProvider;
    private String executiveSummary;
    private List<AnomalyFindingDto> findings;
    private WeeklyPayrollProjectionDto payrollProjection;
    private AttendancePatternsDto attendancePatterns;

    public long getTotalAnomalies() {
        return highCount + mediumCount + lowCount;
    }
}
