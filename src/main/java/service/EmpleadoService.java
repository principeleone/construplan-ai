package service;

import model.Empleado;
import model.Sueldo;

import java.util.List;

public interface EmpleadoService {
    
    // ══════════════════════════════════════════════════════════════════════════
    // CRUD BÁSICO
    // ══════════════════════════════════════════════════════════════════════════
    
    Empleado crear(Empleado empleado);
    Empleado obtenerPorId(int id);
    List<Empleado> listarTodos();
    boolean actualizar(Empleado empleado);
    boolean eliminar(int id);
    boolean activarDesactivar(int id);
    
    // ══════════════════════════════════════════════════════════════════════════
    // EMPLEADOS CON Y SIN USUARIO
    // ══════════════════════════════════════════════════════════════════════════
    
    /**
     * Crea un empleado SIN usuario (para personal sin acceso al sistema)
     */
    Empleado crearEmpleadoSinUsuario(Empleado empleado);
    
    /**
     * Crea un empleado CON usuario (username y password)
     */
    Empleado crearEmpleadoConUsuario(Empleado empleado, String username, String password);
    
    /**
     * Asigna un usuario a un empleado existente que no tenía acceso
     */
    boolean asignarUsuarioAEmpleado(int idEmpleado, String username, String password);
    
    /**
     * Lista empleados que NO tienen usuario asignado
     */
    List<Empleado> listarEmpleadosSinUsuario();
    
    /**
     * Lista empleados que SÍ tienen usuario asignado
     */
    List<Empleado> listarEmpleadosConUsuario();
    
    // ══════════════════════════════════════════════════════════════════════════
    // GESTIÓN DE CATEGORÍA
    // ══════════════════════════════════════════════════════════════════════════
    
    /**
     * Actualiza solo la categoría del empleado
     */
    boolean actualizarCategoria(int idEmpleado, String nuevaCategoria);
    
    // ══════════════════════════════════════════════════════════════════════════
    // GESTIÓN DE SUELDOS
    // ══════════════════════════════════════════════════════════════════════════
    
    /**
     * Asigna un nuevo sueldo al empleado (finaliza el anterior si existe)
     */
    boolean asignarSueldo(int idEmpleado, Sueldo sueldo);
    
    /**
     * Obtiene el sueldo activo del empleado
     */
    Sueldo obtenerSueldoActivo(int idEmpleado);
    
    /**
     * Lista historial de sueldos del empleado
     */
    List<Sueldo> listarHistorialSueldos(int idEmpleado);
    
    // ══════════════════════════════════════════════════════════════════════════
    // CONSULTAS Y BÚSQUEDAS
    // ══════════════════════════════════════════════════════════════════════════
    
    Empleado buscarPorDni(String dni);
    Empleado buscarPorIdUsuario(int idUsuario);
    List<Empleado> buscarPorCategoria(String categoria);
    List<Empleado> listarActivos();
    List<Empleado> listarInactivos();
    int contarEmpleados();
    int contarEmpleadosActivos();
    int contarEmpleadosSinUsuario();
    int contarEmpleadosConUsuario();
}