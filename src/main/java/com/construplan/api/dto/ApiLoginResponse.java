package com.construplan.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiLoginResponse {
    private String token;
    private String tokenType;
    private long expiresInSeconds;
    private ApiUserDto user;
}
