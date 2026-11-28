package dao;

import java.util.LinkedHashMap;
import java.util.List;

import modelos.Cliente;
import util.ResultadoOperacion;

public class ClienteDAO implements ICRUD<Cliente,String>{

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
	public ResultadoOperacion<Void> actualizar(Cliente entidad) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Cliente> obtenerTodos() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultadoOperacion<Cliente> obtener(String cedula) {
		// TODO Auto-generated method stub
		return null;
	}

}
