package com.construplan.ia.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.construplan.ia.model.AnomalyCategory;
import com.construplan.ia.model.AnomalySeverity;
import com.construplan.ia.model.dto.AnomalyFindingDto;

class GeminiSummaryServiceTest {

    @Test
    void usesLocalDeterministicSummaryWhenApiKeyIsEmpty() {
        GeminiSummaryService service = new GeminiSummaryService(true, "", "gemini-2.5-flash");

        AnomalyFindingDto finding = AnomalyFindingDto.builder()
                .severity(AnomalySeverity.ALTA)
                .category(AnomalyCategory.SALIDA_OLVIDADA)
                .employeeName("Juan Pérez")
                .date(LocalDate.of(2026, 11, 27))
                .metricValue("Sin salida")
                .detail("Registra entrada a las 07:30 sin marcación de salida.")
                .build();

        GeminiSummaryService.SummaryResult result = service.summarizeFindings(
                LocalDate.of(2026, 11, 14),
                LocalDate.of(2026, 11, 28),
                12,
                3,
                List.of(finding),
                true);

        assertFalse(result.aiGenerated());
        assertEquals("Motor Estadístico Local", result.provider());
        assertTrue(result.summaryText().contains("Juan Pérez"));
        assertTrue(result.summaryText().contains("1 ALTA"));
    }

    @Test
    void extractsTextFromValidGeminiResponsePayload() {
        GeminiSummaryService service = new GeminiSummaryService(true, "", "gemini-2.5-flash");

        Map<String, Object> payload = Map.of(
                "candidates", List.of(
                        Map.of("content", Map.of(
                                "parts", List.of(Map.of("text", "Priorizar revisión de 1 salida olvidada."))))));

        String extracted = service.extractTextFromGeminiResponse(payload);
        assertEquals("Priorizar revisión de 1 salida olvidada.", extracted);
    }
}
