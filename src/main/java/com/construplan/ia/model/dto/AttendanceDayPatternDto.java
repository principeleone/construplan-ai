package com.construplan.ia.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceDayPatternDto {
    private String dayName;
    private int totalRecords;
    private int forgottenExits;
    private int withoutTaskCount;
    private double overtimeHours;
}
