package com.construplan.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeQrDto {
    private Integer employeeId;
    private String fullName;
    private String dni;
    private String category;
    private String qrToken;
    private String qrPayload;
}
