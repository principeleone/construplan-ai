package com.construplan.ia.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.construplan.ia.model.AnomalyCategory;
import com.construplan.ia.model.AnomalySeverity;
import com.construplan.ia.model.dto.AnomalyFindingDto;

class OllamaSummaryServiceTest {

    @Test
    void usesLocalDeterministicSummaryWhenDisabled() {
        OllamaSummaryService service = new OllamaSummaryService(false, "http://localhost:11434", "qwen3", 60);

        AnomalyFindingDto finding = AnomalyFindingDto.builder()
                .severity(AnomalySeverity.ALTA)
                .category(AnomalyCategory.SALIDA_OLVIDADA)
                .employeeName("Juan Pérez")
                .date(LocalDate.of(2026, 11, 27))
                .metricValue("Sin salida")
                .detail("Registra entrada a las 07:30 sin marcación de salida.")
                .build();

        OllamaSummaryService.SummaryResult result = service.summarizeFindings(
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
    void extractsTextAndStripsThinkBlockFromOllamaResponse() {
        OllamaSummaryService service = new OllamaSummaryService(true, "http://localhost:11434", "qwen3", 60);

        Map<String, Object> payload = Map.of(
                "model", "qwen3",
                "response", "<think>Analizando casos...</think>\nPriorizar revisión de 1 salida olvidada.",
                "done", true);

        String extracted = service.extractTextFromOllamaResponse(payload);
        assertEquals("Priorizar revisión de 1 salida olvidada.", extracted);
    }

    @Test
    void formatsStructuredJsonResponseIntoReadableSpanishText() {
        OllamaSummaryService service = new OllamaSummaryService(true, "http://localhost:11434", "llama3.2", 60);

        String json = "{\"resumen\":\"Revisar 2 alertas altas.\",\"patron\":\"Lunes concentra incidencias.\",\"proyeccion\":\"Cierre estimado en S/ 4,500.\"}";
        String formatted = service.formatStructuredOrPlainText(json);

        assertTrue(formatted.contains("Prioridad de Auditoría: Revisar 2 alertas altas."));
        assertTrue(formatted.contains("Patrón Detectado: Lunes concentra incidencias."));
        assertTrue(formatted.contains("Proyección Semanal: Cierre estimado en S/ 4,500."));
    }
}
