package util;

 public final class Validador {
	
	 /*Esta clase no debe ser instanciada ya que todos sus metodos seran estaticos, por lo tanto, se coloca el constructor como private*/
	 private Validador() {}
	 
	static public ResultadoOperacion<Void> longitudTextoEsValida(String texto, int longitudMinima,
			int longitudMaxima, String mensajeError){
		if(texto == null || texto.length() < longitudMinima || texto.length() > longitudMaxima) {
			return ResultadoOperacion.error(mensajeError);
		}
		return ResultadoOperacion.ok();
	}
	
	static public ResultadoOperacion<Void> longitudTextoEsValida(String texto, int longitudExactaRequerida, String mensajeError){
		if(texto == null || texto.length() != longitudExactaRequerida) return ResultadoOperacion.error(mensajeError);
		return ResultadoOperacion.ok();
	}
	
	public static ResultadoOperacion<Void> textoEsSoloNumerico(String texto, String mensajeError){
		if(texto.matches("[0-9]+")) return ResultadoOperacion.ok();
		return ResultadoOperacion.error(mensajeError);
	}
}
