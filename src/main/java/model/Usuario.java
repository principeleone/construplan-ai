package model;

import java.security.Timestamp;

public class Usuario {
	private int idUsuario;
	private String username;
	private String password;
	private RolUsuario rol;
	private boolean activo;
	 private Timestamp fechaCreacion;
	 
	 private Empleado empleado;
	 
	public Empleado getEmpleado() {
		return empleado;
	}
	public void setEmpleado(Empleado empleado) {
		this.empleado = empleado;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public RolUsuario getRol() {
		return rol;
	}

	public void setRol(RolUsuario rol) {
		this.rol = rol;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}
	public Timestamp getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(Timestamp fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    // Métodos de utilidad
    public String getNombreRol() {
        return rol != null ? rol.name() : null;
    }
    
    public String getDescripcionRol() {
        return rol != null ? rol.getDescripcion() : null;
    }
    
    public String getDashboardUrl() {
        return rol != null ? rol.getDashboardUrl() : "/login";
    }
    
    @Override
    public String toString() {
        return "Usuario{" +
                "idUsuario=" + idUsuario +
                ", username='" + username + '\'' +
                ", rol=" + rol +
                ", activo=" + activo +
                '}';
    }
}
