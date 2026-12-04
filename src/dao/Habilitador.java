package dao;

import util.ResultadoOperacion;

public interface Habilitador<K> {
	public ResultadoOperacion<Void> habilitar(K identificador);
	public ResultadoOperacion<Void> deshabilitar(K identificador);
}
