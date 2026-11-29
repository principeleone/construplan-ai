package com.construplan.portero.model.dto;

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
public class TodayAttendanceSummaryDto {
    private LocalDate date;
    private long totalRegistered;
    private long inShift;
    private long completed;
    private long withoutTask;
    private List<DailyAttendanceItemDto> records;
}
