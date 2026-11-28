package config;

import java.io.InputStream;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;


public class DatabaseConfig {
	private static Properties loadProperties() throws Exception {
        Properties props = new Properties();
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new Exception("No se encontró config.properties en resources");
            }
            props.load(input);
        }
        return props;
    }
	public static Connection getConnection() {
		Connection connection = null;
		try {
			 Properties props = loadProperties();
	            String url = props.getProperty("db.url");
	            String user = props.getProperty("db.user");
	            String password = props.getProperty("db.password");
			
			Class.forName("com.mysql.jdbc.Driver").getDeclaredConstructor().newInstance();
			connection = DriverManager.getConnection(url, user, password);
			System.out.println("Conexion exitosa");
			
		} catch (Exception e) {
			System.out.println("Error en la conexion: " + e.getMessage());
		}
		return connection;
	}
	
	public static void closeConnection(CallableStatement statement) {
		
		if (statement != null) {
			try {
				statement.close();
			} catch (SQLException e) {
				e.printStackTrace(System.err);
				System.out.println("Error al cerrar la conexion: " + e.getMessage());
			}
		}
	}

	public static void closeConnection(Connection connection) {
		if (connection != null) {
		try {
			connection.close();
		} catch (SQLException e) {
			e.printStackTrace(System.err);
			System.out.println("Error al cerrar la conexion: " + e.getMessage());
		}}
	}
	
	public static void closeConnection(ResultSet resultSet) {
		if (resultSet != null) {
		try {
			resultSet.close();
		} catch (SQLException e) {
			e.printStackTrace(System.err);
			System.out.println("Error al cerrar la conexion: " + e.getMessage());
		}}
	}
}
