package com.construplan.portero.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GateEmployeeSummaryDto {
    private Integer id;
    private String fullName;
    private String dni;
    private String category;
}
