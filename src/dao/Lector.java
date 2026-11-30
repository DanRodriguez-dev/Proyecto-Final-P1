package dao;

import java.util.List;

public interface Lector<T,K> {
	
	public T obtener(K identificador);
	public List<T> obtenerTodos();
}
