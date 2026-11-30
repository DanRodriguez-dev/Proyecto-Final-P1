package dao;

import util.ResultadoOperacion;

public interface Creador<T> {
	public ResultadoOperacion<Void> crear(T entidad);
}
