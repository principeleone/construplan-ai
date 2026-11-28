package model;

public enum RolUsuario {
	 EMPLEADO("Empleado", "/empleado/dashboard"),
	    CAMPO("Ingeniero de Campo", "/campo/dashboard"),
	    OFICINA("Ingeniero de Oficina Técnica", "/oficina/dashboard"),
	    ADMIN("Administrador", "/admin/dashboard");
	    
	    private final String descripcion;
	    private final String dashboardUrl;
	    
	    RolUsuario(String descripcion, String dashboardUrl) {
	        this.descripcion = descripcion;
	        this.dashboardUrl = dashboardUrl;
	    }
	    
	    public String getDescripcion() {
	        return descripcion;
	    }
	    
	    public String getDashboardUrl() {
	        return dashboardUrl;
	    }
	    
	    /**
	     * Obtiene el enum desde un String
	     * @param rol nombre del rol
	     * @return RolUsuario correspondiente
	     */
	    public static RolUsuario fromString(String rol) {
	        if (rol == null) {
	            return null;
	        }
	        
	        try {
	            return RolUsuario.valueOf(rol.toUpperCase());
	        } catch (IllegalArgumentException e) {
	            return null;
	        }
	    }
	    
	    /**
	     * Verifica si un rol es válido
	     * @param rol nombre del rol a verificar
	     * @return true si es válido
	     */
	    public static boolean esValido(String rol) {
	        return fromString(rol) != null;
	    }
}