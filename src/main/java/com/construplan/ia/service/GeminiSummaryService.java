package com.construplan.ia.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.construplan.ia.model.AnomalySeverity;
import com.construplan.ia.model.dto.AnomalyFindingDto;

import lombok.extern.slf4j.Slf4j;

/**
 * Genera el resumen ejecutivo en español sobre las anomalías detectadas.
 * Utiliza Google Gemini API vía RestClient cuando está configurada la clave,
 * y cae automáticamente a un resumen estadístico determinístico como respaldo.
 */
@Slf4j
@Service
public class GeminiSummaryService {

    private static final String GEMINI_ENDPOINT_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s";

    private final boolean enabled;
    private final String apiKey;
    private final String model;
    private final RestClient restClient;

    public GeminiSummaryService(
            @Value("${construplan.ai.gemini.enabled:true}") boolean enabled,
            @Value("${construplan.ai.gemini.api-key:}") String apiKey,
            @Value("${construplan.ai.gemini.model:gemini-2.5-flash}") String model) {
        this.enabled = enabled;
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.model = model != null && !model.isBlank() ? model.trim() : "gemini-2.5-flash";

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(15));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public SummaryResult summarizeFindings(
            LocalDate startDate,
            LocalDate endDate,
            int totalRecords,
            int totalPayrolls,
            List<AnomalyFindingDto> findings,
            boolean allowExternalCall) {

        if (findings == null || findings.isEmpty()) {
            return new SummaryResult(
                    false,
                    "Motor Estadístico Local",
                    String.format("Sin anomalías relevantes entre %s y %s (%d registros y %d planillas analizadas). Todo se encuentra dentro de los rangos esperados.",
                            startDate, endDate, totalRecords, totalPayrolls));
        }

        if (!allowExternalCall || !enabled || apiKey.isEmpty()) {
            return new SummaryResult(
                    false,
                    "Motor Estadístico Local",
                    buildDeterministicSummary(startDate, endDate, totalRecords, totalPayrolls, findings));
        }

        try {
            String prompt = buildPrompt(startDate, endDate, totalRecords, totalPayrolls, findings);
            String url = String.format(GEMINI_ENDPOINT_TEMPLATE, model, apiKey);

            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                    "generationConfig", Map.of("temperature", 0.2, "maxOutputTokens", 450));

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            String extracted = extractTextFromGeminiResponse(response);
            if (extracted != null && !extracted.isBlank()) {
                return new SummaryResult(true, "Google Gemini (" + model + ")", extracted.trim());
            }
        } catch (Exception ex) {
            log.warn("No se pudo obtener resumen de Gemini; se usa respaldo estadístico local: {}", ex.getMessage());
        }

        return new SummaryResult(
                false,
                "Motor Estadístico Local (Respaldo)",
                buildDeterministicSummary(startDate, endDate, totalRecords, totalPayrolls, findings));
    }

    @SuppressWarnings("unchecked")
    public String extractTextFromGeminiResponse(Map<String, Object> response) {
        if (response == null) {
            return null;
        }
        Object candidatesObj = response.get("candidates");
        if (!(candidatesObj instanceof List<?> candidates) || candidates.isEmpty()) {
            return null;
        }
        Object first = candidates.get(0);
        if (!(first instanceof Map<?, ?> firstMap)) {
            return null;
        }
        Object contentObj = firstMap.get("content");
        if (!(contentObj instanceof Map<?, ?> contentMap)) {
            return null;
        }
        Object partsObj = contentMap.get("parts");
        if (!(partsObj instanceof List<?> parts) || parts.isEmpty()) {
            return null;
        }
        Object firstPart = parts.get(0);
        if (!(firstPart instanceof Map<?, ?> partMap)) {
            return null;
        }
        Object textObj = partMap.get("text");
        return textObj != null ? textObj.toString() : null;
    }

    private String buildPrompt(
            LocalDate startDate,
            LocalDate endDate,
            int totalRecords,
            int totalPayrolls,
            List<AnomalyFindingDto> findings) {

        StringBuilder sb = new StringBuilder();
        sb.append("Eres un auditor de planillas y asistencia en obra de construcción para ConstruPlan.\n");
        sb.append("Redacta en español un resumen ejecutivo breve (máximo 140 palabras) para el Ingeniero de Oficina.\n");
        sb.append("Indica qué casos de prioridad ALTA y MEDIA deben revisarse primero, sin inventar datos.\n");
        sb.append(String.format("Periodo: %s al %s. Registros analizados: %d. Planillas analizadas: %d.\n",
                startDate, endDate, totalRecords, totalPayrolls));
        sb.append("Hallazgos principales:\n");

        findings.stream().limit(15).forEach(f -> sb.append(String.format(
                "- [%s] %s | %s (%s) | %s | %s\n",
                f.getSeverity(),
                f.getCategory().getDisplayName(),
                f.getEmployeeName(),
                f.getDate(),
                f.getMetricValue(),
                f.getDetail())));

        return sb.toString();
    }

    private String buildDeterministicSummary(
            LocalDate startDate,
            LocalDate endDate,
            int totalRecords,
            int totalPayrolls,
            List<AnomalyFindingDto> findings) {

        long high = findings.stream().filter(f -> f.getSeverity() == AnomalySeverity.ALTA).count();
        long medium = findings.stream().filter(f -> f.getSeverity() == AnomalySeverity.MEDIA).count();
        long low = findings.stream().filter(f -> f.getSeverity() == AnomalySeverity.BAJA).count();

        AnomalyFindingDto top = findings.get(0);
        return String.format(
                "Análisis del %s al %s sobre %d registros diarios y %d planillas: se detectaron %d alertas (%d ALTA, %d MEDIA, %d BAJA). "
                        + "Priorizar revisión de %s (%s - %s): %s",
                startDate, endDate, totalRecords, totalPayrolls, findings.size(), high, medium, low,
                top.getEmployeeName(), top.getCategory().getDisplayName(), top.getSeverity(), top.getDetail());
    }

    public record SummaryResult(boolean aiGenerated, String provider, String summaryText) {}
}
