package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import modelos.Cliente;
import util.ResultadoOperacion;

public class ClienteDAO implements Creador<Cliente>,Lector<Cliente,String>,Modificador<Cliente>,Eliminador<String>{

	private final LinkedHashMap<String,Cliente> hashClientes = new LinkedHashMap<>();
	public ClienteDAO() {
		
	}
	
	@Override
	public ResultadoOperacion<Void> crear(Cliente entidad) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultadoOperacion<Void> eliminar(String cedula) {
		// TODO Auto-generated method stub
		
		return null;
	}

	@Override
	public ResultadoOperacion<Void> actualizar(Cliente clienteActual, Cliente clienteActualizado) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Cliente> obtenerTodos() {
		// TODO Auto-generated method stub
		return Collections.unmodifiableList(new ArrayList<Cliente>(hashClientes.values()));
	}

	@Override
	public Cliente obtener(String cedula) {
		return hashClientes.get(cedula);
	}
	
	public void cargarDatos() throws SQLException{
		String sql = "SELECT cedula,nombres,apellidos,correo,numero_telefonico,numero_licencia,vencimiento_licencia "
				+ "FROM clientes ORDER BY apellidos, nombres";
	}

}
