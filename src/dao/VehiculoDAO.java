package dao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import modelos.Cliente;
import modelos.DatosBaseVehiculo;
import modelos.Vehiculo;
import util.ResultadoOperacion;

public class VehiculoDAO implements Creador<Vehiculo>,Lector<Vehiculo,String>,Modificador<Vehiculo>,Eliminador<String>{
private final LinkedHashMap<String,Vehiculo> hashVehiculos = new LinkedHashMap<>();
	
	public VehiculoDAO(){
		
	}
	
	@Override
	public ResultadoOperacion<Void> crear(Vehiculo entidad) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultadoOperacion<Void> eliminar(String matricula) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultadoOperacion<Void> actualizar(Vehiculo vehiculoActual, Vehiculo vehiculoActualizado) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Vehiculo obtener(String matricula) {
		Vehiculo vehiculo = hashVehiculos.get(matricula);
		return vehiculo;
	}

	@Override
	public List<Vehiculo> obtenerTodos() {
		// TODO Auto-generated method stub
		return Collections.unmodifiableList(new ArrayList<Vehiculo>(hashVehiculos.values()));
	}

}
