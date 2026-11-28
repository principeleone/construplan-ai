package service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

import dao.mysql.RegistroDiarioDAOImpl;
import model.AsignacionTarea;
import model.EstadoRegistro;
import model.Modalidad;
import model.RegistroDiario;
import service.RegistroDiarioService;

public class RegistroDiarioServiceImpl implements RegistroDiarioService {
	
	 private final RegistroDiarioDAOImpl dao = new RegistroDiarioDAOImpl();

	    // ══════════════════════════════════════════════════════════════════════════
	    //  REGISTRO DE ENTRADA
	    //  1. Obtiene la asignación del día (si existe) → determina modalidad
	    //  2. Obtiene la jornada del día según categoría y día de semana
	    //  3. Crea el registro con sp_registro_insertar
	    // ══════════════════════════════════════════════════════════════════════════
	    @Override
	    public RegistroDiario registrarEntrada(int idEmpleado) {
	        LocalDate hoy = LocalDate.now();

	        // Verificar que no haya entrada activa ya
	        if (dao.findRegistroActivoHoy(idEmpleado, hoy) != null) {
	            throw new IllegalStateException("Ya tienes una entrada registrada hoy.");
	        }

	        // Obtener asignación y modalidad del día
	        Object[] asignacion = dao.findAsignacionActivaHoy(idEmpleado, hoy);
	        if (asignacion == null) {
	            throw new IllegalStateException("No tienes asignación de tareas para hoy.");
	        }

	        int    idAsignacion = (int)    asignacion[0];
	        String modalidadStr = (String) asignacion[1];

	        // Jornada del día (según categoría del empleado + día de semana)
	        double jornadaBase = dao.obtenerJornadaDia(idEmpleado, hoy);

	        // Construir y persistir el registro
	        RegistroDiario nuevo = new RegistroDiario();
	        AsignacionTarea at = new AsignacionTarea();
	        at.setIdAsignacion(idAsignacion);
	        at.setModalidad(Modalidad.valueOf(modalidadStr));
	        nuevo.setAsignacion(at);
	        nuevo.setHoraInicio(LocalTime.now());
	        nuevo.setJornadaBaseDia(jornadaBase);
	        nuevo.setEstado(EstadoRegistro.PENDIENTE);

	        dao.save(nuevo);
	        return nuevo;
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  REGISTRAR SALIDA
	    //  Solo disponible cuando modalidad = JORNAL o cuando en TAREA ya se
	    //  marcó la meta completada.
	    //  Llama a sp_registro_salida que recalcula horas con el jornal del día.
	    // ══════════════════════════════════════════════════════════════════════════
	    @Override
	    public RegistroDiario registrarSalida(int idEmpleado) {
	        LocalDate hoy = LocalDate.now();

	        RegistroDiario activo = dao.findRegistroActivoHoy(idEmpleado, hoy);
	        if (activo == null) {
	            throw new IllegalStateException("No tienes una entrada registrada hoy.");
	        }

	        Modalidad modalidad = activo.getAsignacion().getModalidad();

	        // Si es TAREA y aún no completó la meta, no puede marcar salida
	        if (modalidad == Modalidad.TAREA
	                && activo.getAsignacion().getHoraMetaCompletada() == null) {
	            throw new IllegalStateException(
	                    "Debes marcar la tarea como completada antes de registrar salida.");
	        }

	        activo.setHoraFin(LocalTime.now());
	        double jornadaBase = activo.getJornadaBaseDia();

	        if (modalidad == Modalidad.JORNAL) {
	            // SP calcula horas_base y horas_extra en MySQL
	            dao.registrarSalida(activo, jornadaBase);
	        } else {
	            // TAREA: las horas ya se calcularon en completarTarea().
	            // Solo cerramos el registro con la hora física de salida.
	            dao.marcarHoraFin(activo.getIdRegistro(), activo.getHoraFin());
	        }

	        return activo;
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  COMPLETAR TAREA META - solo modalidad TAREA
	    //  El empleado terminó la meta. Las horas restantes del jornal → extras.
	    //  Después de esto el botón cambia a "Registrar Salida".
	    // ══════════════════════════════════════════════════════════════════════════
	    @Override
	    public RegistroDiario completarTarea(int idEmpleado) {
	        LocalDate hoy = LocalDate.now();

	        RegistroDiario activo = dao.findRegistroActivoHoy(idEmpleado, hoy);
	        if (activo == null) {
	            throw new IllegalStateException("No tienes una entrada registrada hoy.");
	        }
	        if (activo.getAsignacion().getModalidad() != Modalidad.TAREA) {
	            throw new IllegalStateException(
	                    "Tu jornada de hoy es por jornal, no por tarea.");
	        }
	        if (activo.getAsignacion().getHoraMetaCompletada() != null) {
	            throw new IllegalStateException("La tarea ya fue marcada como completada.");
	        }

	        LocalTime horaMeta   = LocalTime.now();
	        double    jornadaBase = activo.getJornadaBaseDia();
	        int       idAsig     = activo.getAsignacion().getIdAsignacion();

	        dao.completarTarea(activo, idAsig, horaMeta, jornadaBase);

	        // Reflejar en el objeto para que el Servlet devuelva datos actualizados
	        activo.getAsignacion().setHoraMetaCompletada(horaMeta);
	        return activo;
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  ESTADO DE ASISTENCIA
	    //  Determina qué estado mostrar en el dashboard y qué botones habilitar:
	    //
	    //  SIN_ENTRADA       → solo habilita "Registrar Entrada"
	    //  EN_TURNO_JORNAL   → solo habilita "Registrar Salida"
	    //  EN_TURNO_TAREA    → solo habilita "Tarea Completada"
	    //  TAREA_COMPLETADA  → solo habilita "Registrar Salida"
	    //  JORNADA_COMPLETA  → ambos deshabilitados
	    // ══════════════════════════════════════════════════════════════════════════
	    @Override
	    public String obtenerEstadoAsistencia(int idEmpleado) {
	        LocalDate hoy = LocalDate.now();
	        RegistroDiario activo = dao.findRegistroActivoHoy(idEmpleado, hoy);

	        if (activo != null) {
	            Modalidad modalidad = activo.getAsignacion().getModalidad();
	            boolean metaCompletada = activo.getAsignacion().getHoraMetaCompletada() != null;

	            if (modalidad == Modalidad.TAREA && !metaCompletada) {
	                return "EN_TURNO_TAREA";
	            } else if (modalidad == Modalidad.TAREA && metaCompletada) {
	                return "TAREA_COMPLETADA";
	            } else {
	                return "EN_TURNO_JORNAL";
	            }
	        }

	        if (dao.existeRegistroEnFecha(idEmpleado, hoy)) {
	            return "JORNADA_COMPLETA";
	        }

	        return "SIN_ENTRADA";
	    }

	    @Override
	    public boolean tieneRegistroHoy(int idEmpleado) {
	        return dao.existeRegistroEnFecha(idEmpleado, LocalDate.now());
	    }

	    @Override
	    public RegistroDiario obtenerRegistroActivoHoy(int idEmpleado) {
	        return dao.findRegistroActivoHoy(idEmpleado, LocalDate.now());
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  ESTADÍSTICAS SEMANALES
	    // ══════════════════════════════════════════════════════════════════════════
	    
	    @Override
	    public double obtenerHorasSemanales(int idEmpleado) {
	        LocalDate inicio = inicioSemanaActual();
	        LocalDate fin    = inicio.plusDays(5); // Lun → Sáb
	        return dao.sumHorasBase(idEmpleado, inicio, fin);
	    }

	    @Override
	    public double obtenerHorasExtrasSemanales(int idEmpleado) {
	        LocalDate inicio = inicioSemanaActual();
	        LocalDate fin    = inicio.plusDays(5);
	        return dao.sumHorasExtra(idEmpleado, inicio, fin);
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  CRUD BÁSICO
	    // ══════════════════════════════════════════════════════════════════════════

	    @Override
	    public RegistroDiario crear(RegistroDiario registro) {
	        dao.save(registro);
	        return registro;
	    }

	    @Override
	    public RegistroDiario obtenerPorId(int id) {
	        return dao.findById(id);
	    }

	    @Override
	    public List<RegistroDiario> listarTodos() {
	        return dao.findByEmpleadoAndRango(0,
	                LocalDate.of(2000, 1, 1), LocalDate.now());
	    }

	    @Override
	    public boolean actualizar(RegistroDiario registro) {
	        dao.update(registro);
	        return true;
	    }

	    @Override
	    public boolean eliminar(int id) {
	        RegistroDiario r = dao.findById(id);
	        if (r == null) return false;
	        r.setEstado(EstadoRegistro.OBSERVADO);
	        dao.updateEstado(id, EstadoRegistro.OBSERVADO.name());
	        return true;
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  CONSULTAS POR EMPLEADO
	    // ══════════════════════════════════════════════════════════════════════════

	    @Override
	    public List<RegistroDiario> listarPorEmpleado(int idEmpleado) {
	        return dao.findByEmpleadoAndRango(idEmpleado,
	                LocalDate.of(2000, 1, 1), LocalDate.now());
	    }

	    @Override
	    public List<RegistroDiario> listarPorEmpleadoYFecha(int idEmpleado, LocalDate fecha) {
	        return dao.findByEmpleadoAndRango(idEmpleado, fecha, fecha);
	    }

	    @Override
	    public List<RegistroDiario> listarPorEmpleadoEntreFechas(int idEmpleado,
	                                                              LocalDate inicio,
	                                                              LocalDate fin) {
	        return dao.findByEmpleadoAndRango(idEmpleado, inicio, fin);
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  CONSULTAS POR ASIGNACIÓN Y ESTADO
	    // ══════════════════════════════════════════════════════════════════════════

	    @Override
	    public List<RegistroDiario> listarPorAsignacion(int idAsignacion) {
	        RegistroDiario r = dao.findByAsignacion(idAsignacion);
	        return r != null ? List.of(r) : List.of();
	    }

	    @Override
	    public List<RegistroDiario> listarPendientes() {
	        return listarPorEstado("PENDIENTE");
	    }

	    @Override
	    public List<RegistroDiario> listarPorEstado(String estado) {
	        return listarTodos().stream()
	                .filter(r -> r.getEstado() != null
	                          && r.getEstado().name().equals(estado))
	                .toList();
	    }

	    @Override
	    public int contarRegistrosPendientes() {
	        return listarPendientes().size();
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  VALIDACIÓN Y APROBACIÓN (para rol CAMPO)
	    // ══════════════════════════════════════════════════════════════════════════

	    @Override
	    public boolean aprobar(int idRegistro) {
	        dao.updateEstado(idRegistro, EstadoRegistro.APROBADO.name());
	        return true;
	    }

	    @Override
	    public boolean observar(int idRegistro, String motivo) {
	        dao.updateEstado(idRegistro, EstadoRegistro.OBSERVADO.name());
	        // TODO: Guardar el motivo en la base de datos si es necesario
	        return true;
	    }

	    @Override
	    public boolean aprobarMultiple(List<Integer> ids) {
	        ids.forEach(this::aprobar);
	        return true;
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  ACTUALIZACIÓN DE PRODUCCIÓN
	    // ══════════════════════════════════════════════════════════════════════════

	    @Override
	    public boolean actualizarProduccion(int idRegistro, double produccion) {
	        dao.updateProduccion(idRegistro, produccion);
	        return true;
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  CÁLCULOS Y UTILIDADES
	    // ══════════════════════════════════════════════════════════════════════════

	    @Override
	    public double calcularHorasTrabajadas(String horaInicio, String horaFin) {
	        long minutos = java.time.Duration.between(
	                LocalTime.parse(horaInicio), LocalTime.parse(horaFin)).toMinutes();
	        return minutos / 60.0;
	    }

	    @Override
	    public double obtenerTotalHorasSemanales(int idEmpleado) {
	    	 LocalDate inicio = inicioSemanaActual();
	    	    LocalDate fin    = inicio.plusDays(5);
	        return dao.sumHorasBase(idEmpleado, inicio, fin);
	    }

	    @Override
	    public double obtenerTotalHorasExtrasSemanales(int idEmpleado) {
	    	LocalDate inicio = inicioSemanaActual();
	        return dao.sumHorasExtra(idEmpleado, inicio, inicio.plusDays(5));
	    }

	    @Override
	    public double obtenerTotalHorasDia(int idEmpleado, LocalDate fecha) {
	        return dao.sumHorasBase(idEmpleado, fecha, fecha)
	             + dao.sumHorasExtra(idEmpleado, fecha, fecha);
	    }

	   
	    public boolean tieneRegistroHoy(int idEmpleado, LocalDate fecha) {
	        return dao.existeRegistroEnFecha(idEmpleado, fecha);
	    }

	  
	    public RegistroDiario obtenerRegistroActivoHoy(int idEmpleado, LocalDate fecha) {
	        return dao.findRegistroActivoHoy(idEmpleado, fecha);
	    }

	    // ══════════════════════════════════════════════════════════════════════════
	    //  HELPERS PRIVADOS
	    // ══════════════════════════════════════════════════════════════════════════

	    /**
	     * Obtiene el lunes de la semana actual según configuración peruana (Lun-Sáb).
	     */
	    private LocalDate inicioSemanaActual() {
	        return LocalDate.now()
	                .with(WeekFields.ISO.dayOfWeek(), 1);
	    }

		@Override
		public List<RegistroDiario> obtenerUltimosRegistros(int idEmpleado) {
			 if (idEmpleado <= 0) {
			        throw new IllegalArgumentException("Empleado inválido");
			    }

			    return dao.findLastByEmpleado(idEmpleado, 5);
		}


	
	}