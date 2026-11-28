package dao;

import java.util.LinkedHashMap;
import java.util.List;

import modelos.Vehiculo;
import util.ResultadoOperacion;

public class VehiculoDAO implements ICRUD<Vehiculo,String>{
private final LinkedHashMap<String,Vehiculo> hashVehiculos = new LinkedHashMap<>();
	@Override
	public ResultadoOperacion<Void> crear(Vehiculo entidad) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultadoOperacion<Void> eliminar(String identificador) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultadoOperacion<Void> actualizar(Vehiculo entidad) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultadoOperacion<Vehiculo> obtener(String identificador) {
		Vehiculo vehiculo = hashVehiculos.get(identificador);
		if(vehiculo != null) return ResultadoOperacion.ok(vehiculo);
		return null;
	}

	@Override
	public List<Vehiculo> obtenerTodos() {
		// TODO Auto-generated method stub
		return null;
	}

}
