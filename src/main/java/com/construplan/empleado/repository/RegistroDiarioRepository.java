package com.construplan.empleado.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.construplan.empleado.model.entity.EstadoRegistro;
import com.construplan.empleado.model.entity.RegistroDiario;

@Repository
public interface RegistroDiarioRepository extends JpaRepository<RegistroDiario, Integer> {

       Optional<RegistroDiario> findByAsignacion_IdAsignacion(int idAsignacion);

       // Se usan LEFT JOIN explícitos para no excluir registros de portería sin
       // asignación vinculada
       @Query("SELECT r FROM RegistroDiario r " +
                     "LEFT JOIN FETCH r.asignacion a " +
                     "LEFT JOIN FETCH a.empleado ae " +
                     "LEFT JOIN FETCH a.proyecto " +
                     "LEFT JOIN FETCH a.meta m " +
                     "LEFT JOIN FETCH m.tarea " +
                     "LEFT JOIN FETCH r.empleado e " +
                     "WHERE (ae.idEmpleado = :idEmpleado OR e.idEmpleado = :idEmpleado) " +
                     "AND (a.fecha = :fecha OR (a IS NULL AND r.fecha = :fecha))")
       Optional<RegistroDiario> findByEmpleadoIdAndFecha(@Param("idEmpleado") int idEmpleado,
                     @Param("fecha") LocalDate fecha);

       @Query("SELECT r FROM RegistroDiario r " +
                     "LEFT JOIN FETCH r.asignacion a " +
                     "LEFT JOIN FETCH a.empleado ae " +
                     "LEFT JOIN FETCH a.proyecto " +
                     "LEFT JOIN FETCH a.meta m " +
                     "LEFT JOIN FETCH m.tarea " +
                     "LEFT JOIN FETCH r.empleado e " +
                     "WHERE (ae.idEmpleado = :idEmpleado OR e.idEmpleado = :idEmpleado) " +
                     "ORDER BY COALESCE(a.fecha, r.fecha) DESC, r.idRegistro DESC")
       List<RegistroDiario> findUltimosRegistrosPorEmpleado(@Param("idEmpleado") int idEmpleado);

       @Query("SELECT COALESCE(SUM(r.horasBase), 0.0) FROM RegistroDiario r " +
                     "LEFT JOIN r.asignacion a " +
                     "LEFT JOIN a.empleado ae " +
                     "LEFT JOIN r.empleado e " +
                     "WHERE (ae.idEmpleado = :idEmpleado OR e.idEmpleado = :idEmpleado) " +
                     "AND COALESCE(a.fecha, r.fecha) BETWEEN :inicio AND :fin " +
                     "AND r.estado = 'APROBADO'")
       double sumHorasBaseAprobadas(@Param("idEmpleado") int idEmpleado, @Param("inicio") LocalDate inicio,
                     @Param("fin") LocalDate fin);

       @Query("SELECT COALESCE(SUM(r.horasExtra), 0.0) FROM RegistroDiario r " +
                     "LEFT JOIN r.asignacion a " +
                     "LEFT JOIN a.empleado ae " +
                     "LEFT JOIN r.empleado e " +
                     "WHERE (ae.idEmpleado = :idEmpleado OR e.idEmpleado = :idEmpleado) " +
                     "AND COALESCE(a.fecha, r.fecha) BETWEEN :inicio AND :fin " +
                     "AND r.estado = 'APROBADO'")
       double sumHorasExtraAprobadas(@Param("idEmpleado") int idEmpleado, @Param("inicio") LocalDate inicio,
                     @Param("fin") LocalDate fin);

       // Consulta registros por estado con LEFT JOIN FETCH para soportar registros con
       // o sin asignación
       @Query("SELECT r FROM RegistroDiario r " +
                     "LEFT JOIN FETCH r.asignacion a " +
                     "LEFT JOIN FETCH a.empleado " +
                     "LEFT JOIN FETCH a.proyecto " +
                     "LEFT JOIN FETCH a.meta m " +
                     "LEFT JOIN FETCH m.tarea " +
                     "LEFT JOIN FETCH r.empleado " +
                     "WHERE r.estado = :estado " +
                     "ORDER BY COALESCE(a.fecha, r.fecha) DESC, r.idRegistro DESC")
       List<RegistroDiario> findByEstado(@Param("estado") EstadoRegistro estado);

       // Conteo rápido por estado para el dashboard
       @Query("SELECT COUNT(r) FROM RegistroDiario r WHERE r.estado = :estado")
       long countByEstado(@Param("estado") EstadoRegistro estado);

       // Registros aprobados individuales por empleado y rango de fechas, para generar
       // detalles diarios de planilla
       @Query("SELECT r FROM RegistroDiario r " +
                     "LEFT JOIN FETCH r.asignacion a " +
                     "LEFT JOIN a.empleado ae " +
                     "LEFT JOIN r.empleado e " +
                     "WHERE (ae.idEmpleado = :idEmpleado OR e.idEmpleado = :idEmpleado) " +
                     "AND COALESCE(a.fecha, r.fecha) BETWEEN :inicio AND :fin " +
                     "AND r.estado = 'APROBADO' " +
                     "ORDER BY COALESCE(a.fecha, r.fecha)")
       List<RegistroDiario> findAprobadosByEmpleadoAndRango(
                     @Param("idEmpleado") int idEmpleado,
                     @Param("inicio") LocalDate inicio,
                     @Param("fin") LocalDate fin);

       // Lista todas las asistencias registradas en una fecha específica para el
       // monitor del portero
       @Query("SELECT r FROM RegistroDiario r " +
                     "LEFT JOIN FETCH r.asignacion a " +
                     "LEFT JOIN FETCH a.empleado " +
                     "LEFT JOIN FETCH a.proyecto " +
                     "LEFT JOIN FETCH a.meta m " +
                     "LEFT JOIN FETCH m.tarea " +
                     "LEFT JOIN FETCH r.empleado " +
                     "WHERE (a.fecha = :fecha OR (a IS NULL AND r.fecha = :fecha)) " +
                     "ORDER BY r.idRegistro DESC")
       List<RegistroDiario> findByDateForGate(@Param("fecha") LocalDate fecha);

       // Busca registros de portería sin asignación para conciliarlos cuando Campo
       // asigne la tarea
       @Query("SELECT r FROM RegistroDiario r " +
                     "WHERE r.asignacion IS NULL " +
                     "AND r.empleado.idEmpleado = :idEmpleado " +
                     "AND r.fecha = :fecha")
       List<RegistroDiario> findUnassignedByEmployeeAndDate(
                     @Param("idEmpleado") int idEmpleado,
                     @Param("fecha") LocalDate fecha);

       // Carga registros diarios en un rango de fechas con sus relaciones para análisis estadístico IA sin N+1
       @Query("SELECT r FROM RegistroDiario r " +
                     "LEFT JOIN FETCH r.asignacion a " +
                     "LEFT JOIN FETCH a.empleado " +
                     "LEFT JOIN FETCH a.proyecto " +
                     "LEFT JOIN FETCH a.meta m " +
                     "LEFT JOIN FETCH m.tarea " +
                     "LEFT JOIN FETCH r.empleado " +
                     "WHERE COALESCE(a.fecha, r.fecha) BETWEEN :inicio AND :fin " +
                     "ORDER BY COALESCE(a.fecha, r.fecha) DESC, r.idRegistro DESC")
       List<RegistroDiario> findAllInDateRangeWithDetails(
                     @Param("inicio") LocalDate inicio,
                     @Param("fin") LocalDate fin);
}
