package com.construplan.ia.model.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendancePatternsDto {
    private int totalRecords;
    private int totalWithoutTask;
    private int totalForgottenExits;
    private String peakOvertimeDay;
    private String peakIncidentDay;
    private List<AttendanceDayPatternDto> byDayOfWeek;
    private List<ProjectPatternDto> byProject;
}
