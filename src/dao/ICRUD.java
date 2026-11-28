package dao;

import java.util.List;

import util.ResultadoOperacion;

public interface ICRUD<T,K> {
	public ResultadoOperacion<Void> crear(T entidad);
	public ResultadoOperacion<Void> eliminar(K identificador);
	public ResultadoOperacion<Void> actualizar(T entidad);
	public ResultadoOperacion<T> obtener(K identificador);
	public List<T> obtenerTodos();
}
