package util;

/*El proposito de esta clase es ayudarnos a separar la logica de la UI. La clase que realiza operaciones no es la que debe imprimir el mensaje, por
 * lo cual cada metodo que realice una operacion va a retornar una instancia de esta clase*/
public class ResultadoOperacion<T> {
	private final boolean fueOperacionExitosa;
	private final String mensaje;
	private final T dato;
	
	private ResultadoOperacion(boolean fueOperacionExitosa, String mensaje, T dato) {
		this.fueOperacionExitosa = fueOperacionExitosa;
		this.mensaje = mensaje;
		this.dato = dato;
	}
	static public ResultadoOperacion <Void> ok() {
		return new ResultadoOperacion<>(true,"",null);
	}
	static public <T> ResultadoOperacion <T> ok(T dato) {
		return new ResultadoOperacion<>(true,"",dato);
	}
	static public <T> ResultadoOperacion<T> error(String mensaje) {
		return new ResultadoOperacion<>(false,mensaje,null);
	}
	
	public boolean fueOperacionExitosa() {return this.fueOperacionExitosa;}
	
	public String getMensajeOperacion() {return this.mensaje;}
	
	public T getDatoGenerado() {return this.dato;}
	
}

