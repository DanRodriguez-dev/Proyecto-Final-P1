package dao;

import util.ResultadoOperacion;

public interface Modificador<T> {
	public ResultadoOperacion<Void> actualizar(T entidad, T entidadPropuesta);
}
