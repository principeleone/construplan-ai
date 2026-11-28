package model;

import java.sql.Timestamp;
import java.time.LocalDate;

public class Empleado {
	private int idEmpleado;
	private Usuario usuario; // ⚠️ NULLABLE - puede ser NULL si no tiene usuario
	private String nombres;
	private String apellidos;
	private String dni;
	private String categoria;
	private String direccion;
	private String telefono;
	private LocalDate fechaNacimiento;
	private String banco;
	private String cuentaBancaria;
	private boolean activo;
	private Timestamp fechaRegistro;
	private boolean tieneAccesoSistema;

	public int getIdEmpleado() {
		return idEmpleado;
	}

	public void setIdEmpleado(int idEmpleado) {
		this.idEmpleado = idEmpleado;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public String getNombres() {
		return nombres;
	}

	public void setNombres(String nombres) {
		this.nombres = nombres;
	}

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(LocalDate fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public String getBanco() {
		return banco;
	}

	public void setBanco(String banco) {
		this.banco = banco;
	}

	public String getCuentaBancaria() {
		return cuentaBancaria;
	}

	public void setCuentaBancaria(String cuentaBancaria) {
		this.cuentaBancaria = cuentaBancaria;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}

	public Timestamp getFechaRegistro() {
		return fechaRegistro;
	}

	public void setFechaRegistro(Timestamp fechaRegistro) {
		this.fechaRegistro = fechaRegistro;
	}

	public boolean isTieneAccesoSistema() {
		return tieneAccesoSistema;
	}

	public void setTieneAccesoSistema(boolean tieneAccesoSistema) {
		this.tieneAccesoSistema = tieneAccesoSistema;
	}

	/**
	 * Retorna un badge HTML con el estado de acceso al sistema
	 */
	public String getBadgeAcceso() {
		if (tieneAccesoSistema) {
			return "<span class='px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800'>Con Acceso</span>";
		} else {
			return "<span class='px-2 py-1 text-xs font-semibold rounded-full bg-gray-100 text-gray-800'>Sin Acceso</span>";
		}
	}
}
