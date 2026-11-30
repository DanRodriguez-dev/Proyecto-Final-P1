package dao;

import util.ResultadoOperacion;

public interface Eliminador<K> {
	public ResultadoOperacion<Void> eliminar(K identificador);
}
