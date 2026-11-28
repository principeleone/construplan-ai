package service;

import java.time.LocalDate;
import java.util.List;

import model.RegistroDiario;

public interface RegistroDiarioService {
	 // ══════════════════════════════════════════════════════════════════════════
    // REGISTRO DE ASISTENCIA - MÉTODOS PRINCIPALES
    // ══════════════════════════════════════════════════════════════════════════
    
    /**
     * Registra la entrada del empleado.
     * Valida asignación activa, determina modalidad y crea el registro.
     * @param idEmpleado ID del empleado
     * @return RegistroDiario creado
     * @throws IllegalStateException si ya tiene entrada registrada o no tiene asignación
     */
    RegistroDiario registrarEntrada(int idEmpleado);
    
    /**
     * Registra la salida del empleado.
     * Para JORNAL: calcula horas base y extras automáticamente.
     * Para TAREA: requiere que la tarea esté completada previamente.
     * @param idEmpleado ID del empleado
     * @return RegistroDiario actualizado
     * @throws IllegalStateException si no tiene entrada o (en TAREA) no completó la meta
     */
    RegistroDiario registrarSalida(int idEmpleado);
    
    /**
     * Marca la tarea como completada (solo para modalidad TAREA).
     * Calcula las horas base hasta este momento y las restantes como extras.
     * @param idEmpleado ID del empleado
     * @return RegistroDiario actualizado
     * @throws IllegalStateException si no tiene entrada, no es modalidad TAREA, o ya completó
     */
    RegistroDiario completarTarea(int idEmpleado);
    
    
    List<RegistroDiario> obtenerUltimosRegistros(int idEmpleado);
    
    // ══════════════════════════════════════════════════════════════════════════
    // ESTADO Y VALIDACIONES PARA DASHBOARD
    // ══════════════════════════════════════════════════════════════════════════
    
    /**
     * Determina el estado actual de asistencia del empleado.
     * @param idEmpleado ID del empleado
     * @return Estado: SIN_ENTRADA, EN_TURNO_JORNAL, EN_TURNO_TAREA, 
     *                 TAREA_COMPLETADA, JORNADA_COMPLETA
     */
    String obtenerEstadoAsistencia(int idEmpleado);
    
    /**
     * Verifica si el empleado tiene registro hoy.
     * @param idEmpleado ID del empleado
     * @return true si tiene registro
     */
    boolean tieneRegistroHoy(int idEmpleado);
    
    /**
     * Obtiene el registro activo del día (sin hora de salida).
     * @param idEmpleado ID del empleado
     * @return RegistroDiario activo o null
     */
    RegistroDiario obtenerRegistroActivoHoy(int idEmpleado);
    
    // ══════════════════════════════════════════════════════════════════════════
    // ESTADÍSTICAS SEMANALES
    // ══════════════════════════════════════════════════════════════════════════
    
    /**
     * Suma las horas base de la semana actual (Lunes a Sábado).
     * @param idEmpleado ID del empleado
     * @return Total de horas base
     */
    double obtenerHorasSemanales(int idEmpleado);
    
    /**
     * Suma las horas extras de la semana actual (Lunes a Sábado).
     * @param idEmpleado ID del empleado
     * @return Total de horas extras
     */
    double obtenerHorasExtrasSemanales(int idEmpleado);
    
    // ══════════════════════════════════════════════════════════════════════════
    // CRUD BÁSICO
    // ══════════════════════════════════════════════════════════════════════════
    
    RegistroDiario crear(RegistroDiario registro);
    RegistroDiario obtenerPorId(int id);
    List<RegistroDiario> listarTodos();
    boolean actualizar(RegistroDiario registro);
    boolean eliminar(int id);
    
    // ══════════════════════════════════════════════════════════════════════════
    // CONSULTAS POR EMPLEADO
    // ══════════════════════════════════════════════════════════════════════════
    
    List<RegistroDiario> listarPorEmpleado(int idEmpleado);
    List<RegistroDiario> listarPorEmpleadoYFecha(int idEmpleado, LocalDate fecha);
    List<RegistroDiario> listarPorEmpleadoEntreFechas(int idEmpleado, LocalDate inicio, LocalDate fin);
    
    // ══════════════════════════════════════════════════════════════════════════
    // CONSULTAS POR ASIGNACIÓN Y ESTADO
    // ══════════════════════════════════════════════════════════════════════════
    
    List<RegistroDiario> listarPorAsignacion(int idAsignacion);
    List<RegistroDiario> listarPendientes();
    List<RegistroDiario> listarPorEstado(String estado);
    int contarRegistrosPendientes();
    
    // ══════════════════════════════════════════════════════════════════════════
    // VALIDACIÓN Y APROBACIÓN (para rol CAMPO)
    // ══════════════════════════════════════════════════════════════════════════
    
    boolean aprobar(int idRegistro);
    boolean observar(int idRegistro, String motivo);
    boolean aprobarMultiple(List<Integer> idsRegistros);
    
    // ══════════════════════════════════════════════════════════════════════════
    // ACTUALIZACIÓN DE PRODUCCIÓN
    // ══════════════════════════════════════════════════════════════════════════
    
    boolean actualizarProduccion(int idRegistro, double produccionReal);
    
    // ══════════════════════════════════════════════════════════════════════════
    // CÁLCULOS Y UTILIDADES
    // ══════════════════════════════════════════════════════════════════════════
    
    /**
     * Calcula horas trabajadas entre dos horas en formato String.
     * @param horaInicio formato HH:mm
     * @param horaFin formato HH:mm
     * @return Horas trabajadas en decimal
     */
    double calcularHorasTrabajadas(String horaInicio, String horaFin);
    
    
    
    /**
     * Obtiene total de horas base en una semana específica.
     * @param idEmpleado ID del empleado
     * @return Total de horas base
     */
    double obtenerTotalHorasSemanales(int idEmpleado);
    
    /**
     * Obtiene total de horas extras en una semana específica.
     * @param idEmpleado ID del empleado   
     * @return Total de horas extras
     */
    double obtenerTotalHorasExtrasSemanales(int idEmpleado);
    
    /**
     * Obtiene total de horas (base + extras) de un día específico.
     * @param idEmpleado ID del empleado
     * @param fecha Fecha a consultar
     * @return Total de horas del día
     */
    double obtenerTotalHorasDia(int idEmpleado, LocalDate fecha);
}
