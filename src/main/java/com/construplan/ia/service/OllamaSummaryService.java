package com.construplan.ia.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.construplan.ia.model.AnomalySeverity;
import com.construplan.ia.model.dto.AnomalyFindingDto;
import com.construplan.ia.model.dto.AttendancePatternsDto;
import com.construplan.ia.model.dto.WeeklyPayrollProjectionDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * Genera el resumen ejecutivo en español sobre anomalías, patrones y proyección semanal
 * conectándose a Ollama local (/api/generate) con formato JSON y respaldo estadístico.
 */
@Slf4j
@Service
public class OllamaSummaryService {

    private static final String OLLAMA_GENERATE_PATH = "/api/generate";
    private static final Pattern THINK_BLOCK_PATTERN = Pattern.compile("<think>[\\s\\S]*?</think>", Pattern.CASE_INSENSITIVE);

    private final boolean enabled;
    private final String baseUrl;
    private final String model;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public OllamaSummaryService(
            @Value("${construplan.ai.ollama.enabled:true}") boolean enabled,
            @Value("${construplan.ai.ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${construplan.ai.ollama.model:llama3.2}") String model,
            @Value("${construplan.ai.ollama.timeout-seconds:60}") long timeoutSeconds,
            ObjectMapper objectMapper) {
        this.enabled = enabled;
        this.baseUrl = normalizeBaseUrl(baseUrl);
        this.model = model != null && !model.isBlank() ? model.trim() : "llama3.2";
        this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();

        long effectiveTimeout = Math.max(5L, timeoutSeconds);
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(effectiveTimeout));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public OllamaSummaryService(boolean enabled, String baseUrl, String model, long timeoutSeconds) {
        this(enabled, baseUrl, model, timeoutSeconds, new ObjectMapper());
    }

    public SummaryResult summarizeFindings(
            LocalDate startDate,
            LocalDate endDate,
            int totalRecords,
            int totalPayrolls,
            List<AnomalyFindingDto> findings,
            boolean allowExternalCall) {
        return summarizeFindings(startDate, endDate, totalRecords, totalPayrolls, findings, null, null, allowExternalCall);
    }

    public SummaryResult summarizeFindings(
            LocalDate startDate,
            LocalDate endDate,
            int totalRecords,
            int totalPayrolls,
            List<AnomalyFindingDto> findings,
            WeeklyPayrollProjectionDto projection,
            AttendancePatternsDto patterns,
            boolean allowExternalCall) {

        boolean hasFindings = findings != null && !findings.isEmpty();
        boolean hasProjection = projection != null && projection.getProjectedWeeklyCost() != null;

        if (!hasFindings && !hasProjection) {
            return new SummaryResult(
                    false,
                    "Motor Estadístico Local",
                    String.format("Sin anomalías relevantes entre %s y %s (%d registros y %d planillas analizadas). Todo se encuentra dentro de los rangos esperados.",
                            startDate, endDate, totalRecords, totalPayrolls));
        }

        if (!allowExternalCall || !enabled || baseUrl.isEmpty()) {
            return new SummaryResult(
                    false,
                    "Motor Estadístico Local",
                    buildDeterministicSummary(startDate, endDate, totalRecords, totalPayrolls, findings, projection, patterns));
        }

        try {
            String prompt = buildPrompt(startDate, endDate, totalRecords, totalPayrolls, findings, projection, patterns);
            String url = baseUrl + OLLAMA_GENERATE_PATH;

            Map<String, Object> body = Map.of(
                    "model", model,
                    "prompt", prompt,
                    "stream", false,
                    "format", "json",
                    "keep_alive", "10m",
                    "options", Map.of("temperature", 0.2, "num_predict", 300));

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            String extracted = extractTextFromOllamaResponse(response);
            if (extracted != null && !extracted.isBlank()) {
                return new SummaryResult(true, "Ollama Local (" + model + ")", formatStructuredOrPlainText(extracted));
            }
        } catch (Exception ex) {
            log.warn("No se pudo obtener resumen de Ollama local ({}); se usa respaldo estadístico local: {}",
                    baseUrl, ex.getMessage());
        }

        return new SummaryResult(
                false,
                "Motor Estadístico Local (Respaldo)",
                buildDeterministicSummary(startDate, endDate, totalRecords, totalPayrolls, findings, projection, patterns));
    }

    /**
     * Extrae el texto generado por Ollama y limpia posibles bloques de razonamiento interno (<think>).
     */
    public String extractTextFromOllamaResponse(Map<String, Object> response) {
        if (response == null) {
            return null;
        }
        Object textObj = response.get("response");
        if (textObj == null) {
            return null;
        }
        String cleaned = THINK_BLOCK_PATTERN.matcher(textObj.toString()).replaceAll("").trim();
        return cleaned.isEmpty() ? null : cleaned;
    }

    /**
     * Convierte la respuesta JSON estructurada de Ollama en un texto legible en español;
     * si el modelo devolvió texto plano, lo retorna tal cual.
     */
    public String formatStructuredOrPlainText(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }
        String trimmed = rawText.trim();
        if (!trimmed.startsWith("{")) {
            return trimmed;
        }
        try {
            Map<String, Object> json = objectMapper.readValue(trimmed, new TypeReference<>() {});
            StringBuilder formatted = new StringBuilder();
            appendIfPresent(formatted, "📌 Prioridad de Auditoría: ", json.get("resumen"));
            appendIfPresent(formatted, "📊 Patrón Detectado: ", json.get("patron"));
            appendIfPresent(formatted, "💰 Proyección Semanal: ", json.get("proyeccion"));
            String result = formatted.toString().trim();
            return result.isEmpty() ? trimmed : result;
        } catch (Exception ignored) {
            return trimmed;
        }
    }

    private void appendIfPresent(StringBuilder sb, String label, Object value) {
        if (value == null) {
            return;
        }
        String text = value.toString().trim();
        if (!text.isEmpty()) {
            if (!sb.isEmpty()) {
                sb.append("\n\n");
            }
            sb.append(label).append(text);
        }
    }

    private String normalizeBaseUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return "";
        }
        String trimmed = rawUrl.trim();
        return trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
    }

    private String buildPrompt(
            LocalDate startDate,
            LocalDate endDate,
            int totalRecords,
            int totalPayrolls,
            List<AnomalyFindingDto> findings,
            WeeklyPayrollProjectionDto projection,
            AttendancePatternsDto patterns) {

        StringBuilder sb = new StringBuilder();
        sb.append("Eres auditor de planillas y asistencia de obra en ConstruPlan.\n");
        sb.append("Responde EXCLUSIVAMENTE en español y en JSON válido con exactamente 3 claves de texto breve (máximo 45 palabras por clave): ");
        sb.append("{\"resumen\": \"...\", \"patron\": \"...\", \"proyeccion\": \"...\"}.\n");
        sb.append("No inventes cifras; usa solo los datos proporcionados.\n");
        sb.append(String.format("Periodo: %s al %s. Registros: %d. Planillas: %d.\n",
                startDate, endDate, totalRecords, totalPayrolls));

        if (projection != null) {
            sb.append(String.format(
                    "Proyección semana actual (%s al %s, día %d de %d): acumulado S/ %s, proyectado S/ %s, promedio histórico 4 semanas S/ %s (variación %.1f%%, tendencia %s), horas extra proyectadas %.2f.\n",
                    projection.getWeekStart(), projection.getWeekEnd(),
                    projection.getElapsedWorkDays(), projection.getTotalWorkDays(),
                    projection.getAccumulatedCostToDate(), projection.getProjectedWeeklyCost(),
                    projection.getHistoricalWeeklyAverage(), projection.getVariationPercentage(),
                    projection.getTrendLabel(), projection.getProjectedExtraHours()));
        }

        if (patterns != null) {
            sb.append(String.format(
                    "Patrones: día pico horas extra=%s, día pico incidencias=%s, sin tarea=%d, salidas olvidadas=%d.\n",
                    patterns.getPeakOvertimeDay(), patterns.getPeakIncidentDay(),
                    patterns.getTotalWithoutTask(), patterns.getTotalForgottenExits()));
        }

        if (findings != null && !findings.isEmpty()) {
            sb.append("Hallazgos principales:\n");
            findings.stream().limit(10).forEach(f -> sb.append(String.format(
                    "- [%s] %s | %s (%s) | %s\n",
                    f.getSeverity(),
                    f.getCategory().getDisplayName(),
                    f.getEmployeeName(),
                    f.getDate(),
                    f.getMetricValue())));
        }

        return sb.toString();
    }

    private String buildDeterministicSummary(
            LocalDate startDate,
            LocalDate endDate,
            int totalRecords,
            int totalPayrolls,
            List<AnomalyFindingDto> findings,
            WeeklyPayrollProjectionDto projection,
            AttendancePatternsDto patterns) {

        StringBuilder sb = new StringBuilder();
        if (findings != null && !findings.isEmpty()) {
            long high = findings.stream().filter(f -> f.getSeverity() == AnomalySeverity.ALTA).count();
            long medium = findings.stream().filter(f -> f.getSeverity() == AnomalySeverity.MEDIA).count();
            long low = findings.stream().filter(f -> f.getSeverity() == AnomalySeverity.BAJA).count();
            AnomalyFindingDto top = findings.get(0);

            sb.append(String.format(
                    "Análisis del %s al %s sobre %d registros diarios y %d planillas: %d alertas (%d ALTA, %d MEDIA, %d BAJA). Priorizar %s (%s): %s",
                    startDate, endDate, totalRecords, totalPayrolls, findings.size(), high, medium, low,
                    top.getEmployeeName(), top.getCategory().getDisplayName(), top.getDetail()));
        } else {
            sb.append(String.format("Sin anomalías detectadas entre %s y %s (%d registros).", startDate, endDate, totalRecords));
        }

        if (patterns != null && patterns.getTotalRecords() > 0) {
            sb.append(String.format(" | Patrón: pico de horas extra en %s y pico de incidencias en %s.",
                    patterns.getPeakOvertimeDay(), patterns.getPeakIncidentDay()));
        }

        if (projection != null && projection.getProjectedWeeklyCost() != null) {
            sb.append(String.format(" | Proyección semanal: S/ %s (histórico: S/ %s).",
                    projection.getProjectedWeeklyCost(), projection.getHistoricalWeeklyAverage()));
        }

        return sb.toString();
    }

    public record SummaryResult(boolean aiGenerated, String provider, String summaryText) {}
}
