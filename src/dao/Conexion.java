package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
	private static final String URL = "jdbc:sqlserver://localhost:1433;"
			+ "databaseName=AlquilerVehiculos;"
			+ "encrypt=true;"
			+ "trustServerCertificate=true;"
			+ "loginTimeout=30";
	private static final String USUARIO = "sa";
	private static final String CONTRA = "12345";
	
	private static Conexion instancia;
	private Connection conexion;
	
	private Conexion() throws SQLException{
		try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de SQL Server.", e);
        }
		this.conexion = DriverManager.getConnection(URL, USUARIO, CONTRA);
	}
	public static synchronized Conexion getInstancia() throws SQLException {
		if(instancia == null) {
			instancia = new Conexion();
		}
		return instancia;
	}
	
	public synchronized Connection getConexion() throws SQLException{
		if(conexion == null || conexion.isClosed()) {
			conexion = DriverManager.getConnection(URL, USUARIO, CONTRA);
		}
		return conexion;
	}
	
	public synchronized void cerrarConexion() {
		try {
			if(conexion != null && !conexion.isClosed()) {
				conexion.close();
			}
		}catch(SQLException ex) {
			
		}
	}
	
}
