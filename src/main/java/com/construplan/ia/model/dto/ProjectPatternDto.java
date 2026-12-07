package com.construplan.ia.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectPatternDto {
    private String projectName;
    private int totalRecords;
    private double overtimeHours;
    private int withoutTaskCount;
    private int completedGoals;
    private double goalCompletionRate;
}
