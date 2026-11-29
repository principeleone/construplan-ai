package com.construplan.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiUserDto {
    private Integer id;
    private String username;
    private String role;
    private String roleDescription;
}
