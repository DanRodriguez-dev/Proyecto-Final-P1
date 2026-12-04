package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import modelos.Cliente;
import modelos.EstadoClienteEnum;
import util.ResultadoOperacion;

public class ClienteDAO implements Creador<Cliente>,Lector<Cliente,String>,Modificador<Cliente>,Eliminador<String>,
Habilitador<String>{

	private final LinkedHashMap<String,Cliente> hashClientes = new LinkedHashMap<>();
	private Connection conexion;
	public ClienteDAO() throws SQLException{
		String query = "SELECT cedula,nombres,apellidos,correo,numero_telefonico,numero_licencia,vencimiento_licencia,estado"
				+ " FROM clientes ORDER BY apellidos, nombres";
		conexion = Conexion.getInstancia().getConexion();
		
		try(PreparedStatement ps = conexion.prepareStatement(query);
			ResultSet rs = ps.executeQuery()){
				hashClientes.clear();
				while(rs.next()) {
					Cliente cliente = new Cliente(
							rs.getString("cedula"),
							rs.getString("nombres"),
							rs.getString("apellidos"),
							rs.getString("correo"),
							rs.getString("numero_telefonico"),
							rs.getString("numero_licencia"),
							rs.getObject("vencimiento_licencia",LocalDate.class),
							EstadoClienteEnum.valueOf(rs.getString("estado"))
							);
					hashClientes.put(cliente.getCedula(), cliente);
				}
		}
	}
	
	@Override
	public ResultadoOperacion<Void> crear(Cliente cliente) {
		String query = "INSERT INTO CLIENTES (cedula,nombres,apellidos,correo,numero_telefonico,numero_licencia"
				+ ",vencimiento_licencia,estado) VALUES (?,?,?,?,?,?,?,?)";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			ps.setString(1, cliente.getCedula());
			ps.setString(2, cliente.getNombres());
			ps.setString(3, cliente.getApellidos());
			ps.setString(4, cliente.getCorreo());
			ps.setString(5, cliente.getNumeroTelefonico());
			ps.setString(6, cliente.getNumeroLicenciaConducir());
			ps.setDate(7, Date.valueOf(cliente.getVencimientoLicencia()));
			ps.setString(8, cliente.getEstadoCliente().toString());
			ps.executeUpdate();
			
		}catch(SQLException ex) {
			System.out.println(ex.getMessage());
			return ResultadoOperacion.error("Error al crear cliente");
		}
		hashClientes.put(cliente.getCedula(), cliente);
		return ResultadoOperacion.ok();
	}

	@Override
	public ResultadoOperacion<Void> eliminar(String cedula) {
		String query = "DELETE FROM clientes WHERE cedula = ?";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			ps.setString(1, cedula);
			if(ps.executeUpdate() == 0) return ResultadoOperacion.error("El cliente no existe");
		}catch(SQLException ex) {
			System.out.println(ex.getMessage());
			return ResultadoOperacion.error("Error al eliminar cliente");
		}
		hashClientes.remove(cedula);
		
		return ResultadoOperacion.ok();
	}
	
	public ResultadoOperacion<Void> deshabilitar(String cedula){
		String query = "UPDATE clientes SET estado = ? WHERE cedula = ?";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			ps.setString(1, EstadoClienteEnum.INACTIVO.toString());
			ps.setString(2, cedula);
			if(ps.executeUpdate() == 0) return ResultadoOperacion.error("El cliente no existe");
		}catch(SQLException ex) {
			System.out.println(ex.getMessage());
			return ResultadoOperacion.error("Error al deshabilitar cliente");
		}
		hashClientes.get(cedula).setEstadoCliente(EstadoClienteEnum.INACTIVO);
		return ResultadoOperacion.ok();
	}
	
	@Override
	public ResultadoOperacion<Void> habilitar(String cedula) {
		String query = "UPDATE clientes SET estado = ? WHERE cedula = ?";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			ps.setString(1, EstadoClienteEnum.ACTIVO.toString());
			ps.setString(2, cedula);
			if(ps.executeUpdate() == 0) return ResultadoOperacion.error("El cliente no existe");
		}catch(SQLException ex) {
			System.out.println(ex.getMessage());
			return ResultadoOperacion.error("Error al habilitar cliente");
		}
		hashClientes.get(cedula).setEstadoCliente(EstadoClienteEnum.ACTIVO);
		return ResultadoOperacion.ok();
	}
	

	@Override
	public ResultadoOperacion<Void> actualizar(Cliente clienteActual, Cliente clienteActualizado) {
		String query = "UPDATE clientes SET nombres = ?, apellidos = ?, correo = ?, numero_telefonico = ?, numero_licencia = ?"
				+ ",vencimiento_licencia = ? WHERE cedula = ?";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			ps.setString(1, clienteActualizado.getNombres());
			ps.setString(2, clienteActualizado.getApellidos());
			ps.setString(3, clienteActualizado.getCorreo());
			ps.setString(4, clienteActualizado.getNumeroTelefonico());
			ps.setString(5,clienteActualizado.getNumeroLicenciaConducir());
			ps.setDate(6, Date.valueOf(clienteActualizado.getVencimientoLicencia()));
			ps.setString(7, clienteActualizado.getCedula());
			if(ps.executeUpdate() == 0) return ResultadoOperacion.error("El cliente no existe");
		}catch(SQLException ex) {
			System.out.println(ex.getMessage());
			return ResultadoOperacion.error("Error al actualizar los datos del cliente");
		}
		clienteActual.aplicarCambios(clienteActualizado);
		return ResultadoOperacion.ok();
	}

	@Override
	public List<Cliente> obtenerTodos() {
		return Collections.unmodifiableList(new ArrayList<Cliente>(hashClientes.values()));
	}

	@Override
	public Cliente obtener(String cedula) {
		return hashClientes.get(cedula);
	}
	

}