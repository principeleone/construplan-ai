package com.construplan.oficina.controller;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.construplan.ia.model.dto.AnomalyAuditReportDto;
import com.construplan.ia.service.AnomalyAuditService;

import lombok.RequiredArgsConstructor;

/**
 * Panel de Auditoría IA para el Ingeniero de Oficina.
 * Carga de forma instantánea con el motor estadístico local y consulta Ollama solo bajo demanda.
 */
@Controller
@RequestMapping("/oficina/auditoria-ia")
@RequiredArgsConstructor
public class OficinaAuditController {

    private final AnomalyAuditService anomalyAuditService;

    @GetMapping
    public String showAuditPanel(
            @RequestParam(name = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(name = "conIa", required = false, defaultValue = "false") boolean withAiSummary,
            Model model) {

        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(14);

        AnomalyAuditReportDto report = anomalyAuditService.generateAuditReport(
                effectiveStart, effectiveEnd, withAiSummary);

        model.addAttribute("report", report);
        model.addAttribute("desde", report.getStartDate());
        model.addAttribute("hasta", report.getEndDate());
        model.addAttribute("conIa", withAiSummary);
        model.addAttribute("active", "auditoria");
        return "oficina/auditoria-ia";
    }

    /**
     * Endpoint asíncrono para interpretar los hallazgos con Ollama local desde el modal sin recargar la vista.
     */
    @GetMapping("/interpretar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> interpretWithLocalAi(
            @RequestParam(name = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(14);

        AnomalyAuditReportDto report = anomalyAuditService.generateAuditReport(
                effectiveStart, effectiveEnd, true);

        return ResponseEntity.ok(Map.of(
                "aiGenerated", report.isAiGenerated(),
                "provider", report.getAiProvider(),
                "summary", report.getExecutiveSummary(),
                "totalAnomalies", report.getTotalAnomalies(),
                "highCount", report.getHighCount(),
                "mediumCount", report.getMediumCount(),
                "lowCount", report.getLowCount()));
    }
}
