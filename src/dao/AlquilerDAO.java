package dao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import modelos.Alquiler;
import util.ResultadoOperacion;

public class AlquilerDAO implements Creador<Alquiler>,Lector<Alquiler,Integer>{
	private LinkedHashMap<Integer,Alquiler> hashAlquiler = new LinkedHashMap<>();
	
	@Override
	public ResultadoOperacion<Void> crear(Alquiler entidad) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Alquiler obtener(Integer identificador) {
		return hashAlquiler.get(identificador);
	}

	@Override
	public List<Alquiler> obtenerTodos() {
		return Collections.unmodifiableList(new ArrayList<Alquiler>(hashAlquiler.values()));
	}
	
}
