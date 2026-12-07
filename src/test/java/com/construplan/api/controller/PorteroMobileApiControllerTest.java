package com.construplan.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.construplan.api.exception.ApiExceptionHandler;
import com.construplan.portero.exception.GateAccessException;
import com.construplan.portero.model.dto.GateEmployeeSummaryDto;
import com.construplan.portero.model.dto.GateScanResponse;
import com.construplan.portero.service.GateAccessService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@ExtendWith(MockitoExtension.class)
class PorteroMobileApiControllerTest {

    @Mock
    private GateAccessService gateAccessService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PorteroMobileApiController controller = new PorteroMobileApiController(gateAccessService);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();
    }

    @Test
    void returnsOkWithMonitorWarningWhenEmployeeHasNoTask() throws Exception {
        GateScanResponse response = GateScanResponse.builder()
                .success(true)
                .action("ENTRADA")
                .recordId(105)
                .timestamp("07:32:14")
                .date(LocalDate.of(2026, 12, 6))
                .employee(GateEmployeeSummaryDto.builder()
                        .id(8)
                        .fullName("Carlos Mendoza")
                        .dni("45678912")
                        .category("OPERARIO")
                        .build())
                .hasAssignedTask(false)
                .projectName("Sin proyecto asignado")
                .taskName("Sin tarea asignada")
                .alertSentToFieldEngineer(true)
                .message("Ingreso registrado correctamente a las 07:32:14.")
                .warningMessage("No tienes una tarea asignada para hoy. Por favor, acércate a tu MONITOR a cargo para que se te asigne tu tarea.")
                .build();

        when(gateAccessService.processScan(any(), eq("portero1"))).thenReturn(response);

        mockMvc.perform(post("/api/v1/portero/scan")
                        .principal(new UsernamePasswordAuthenticationToken("portero1", "pass"))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"qrCode\":\"CP2:uuid-123\",\"mode\":\"AUTO\",\"source\":\"IOS_QR\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.action").value("ENTRADA"))
                .andExpect(jsonPath("$.hasAssignedTask").value(false))
                .andExpect(jsonPath("$.alertSentToFieldEngineer").value(true))
                .andExpect(jsonPath("$.warningMessage").value(org.hamcrest.Matchers.containsString("MONITOR a cargo")));
    }

    @Test
    void returnsConflictJsonErrorWhenDebounceIsActive() throws Exception {
        when(gateAccessService.processScan(any(), eq("portero1")))
                .thenThrow(new GateAccessException("DEBOUNCE_ACTIVE", HttpStatus.CONFLICT,
                        "El ingreso acaba de ser registrado. Espere unos minutos antes de marcar salida."));

        mockMvc.perform(post("/api/v1/portero/scan")
                        .principal(new UsernamePasswordAuthenticationToken("portero1", "pass"))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"qrCode\":\"CP2:uuid-123\",\"mode\":\"AUTO\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.errorCode").value("DEBOUNCE_ACTIVE"));
    }
}
