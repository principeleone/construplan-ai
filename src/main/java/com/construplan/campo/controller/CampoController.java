package com.construplan.campo.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.construplan.empleado.model.entity.EstadoRegistro;
import com.construplan.empleado.model.entity.EstadoTicket;
import com.construplan.empleado.repository.RegistroDiarioRepository;
import com.construplan.empleado.service.RegistroDiarioService;
import com.construplan.empleado.service.TicketService;
import com.construplan.portero.service.FieldAlertService;

@Controller
@RequestMapping("/campo")
public class CampoController {
	// RegistroDiarioService, TicketService, AsignacionTareaService
    // se inyectan cuando los implementes
	 @Autowired
	    private RegistroDiarioService registroDiarioService;
	 
	 @Autowired
	    private TicketService ticketService;

	 @Autowired
	    private FieldAlertService fieldAlertService;

	 @Autowired
	    private RegistroDiarioRepository registroDiarioRepository;
	 
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {

        LocalDate hoy = LocalDate.now();

        // Conteo real de registros pendientes, tickets, alertas de portería y personal en obra hoy
        long registrosPendientes = registroDiarioService.contarRegistrosPorEstado(EstadoRegistro.PENDIENTE);
        long ticketsAbiertos     = ticketService.countByStatus(EstadoTicket.ABIERTO) + ticketService.countByStatus(EstadoTicket.EN_REVISION);
        long alertasPendientes   = fieldAlertService.countPendingAlerts();
        long empleadosActivos    = registroDiarioRepository.findByDateForGate(hoy).stream()
                .filter(r -> r.getHoraInicio() != null && r.getHoraFin() == null)
                .count();
        int tareasSemanales     = 0;

        model.addAttribute("fechaActual",         hoy.format(DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", new Locale("es", "PE"))));
        model.addAttribute("registrosPendientes", registrosPendientes);
        model.addAttribute("ticketsAbiertos",     ticketsAbiertos);
        model.addAttribute("alertasPendientes",   alertasPendientes);
        model.addAttribute("alertasRecientes",    fieldAlertService.getPendingAlerts().stream().limit(5).toList());
        model.addAttribute("empleadosActivos",    empleadosActivos);
        model.addAttribute("tareasSemanales",     tareasSemanales);

        return "campo/dashboard";
    }
}
