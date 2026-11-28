package modelos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;

import util.ResultadoOperacion;

public abstract class Vehiculo {
	private final String matricula;
	private String marca;
	private String modelo;
	private int anioLanzamiento;
	private double kilometraje;
	private BigDecimal valoracionDeMercado;
	private EstadoVehiculoEnum estado;
	private TransmisionVehiculoEnum tipoTransmision;
	private static final BigDecimal PORCENTAJE_SEGURO = new BigDecimal("0.0003");
	
	
	/*public Vehiculo(String matricula, String marca, String modelo, int anioLanzamiento, double kilometraje, BigDecimal valoracionDeMercado,
		EstadoVehiculoEnum estado, TransmisionVehiculoEnum tipoTransmision) {
		this.matricula = matricula;
		this.marca = marca;
		this.modelo = modelo;
		this.anioLanzamiento = anioLanzamiento;
		this.kilometraje = kilometraje;
		this.valoracionDeMercado = valoracionDeMercado;
		this.estado = estado;
		this.tipoTransmision = tipoTransmision;
	}*/
	
	public Vehiculo(DatosBaseVehiculo d) {
		this.matricula = d.matricula();
		this.marca = d.marca();
		this.modelo = d.modelo();
		this.anioLanzamiento = d.anioLanzamiento();
		this.kilometraje = d.kilometraje();
		this.valoracionDeMercado = d.valoracionDeMercado();
		this.estado = d.estado();
		this.tipoTransmision = d.tipoTransmision();
	}


	public String getMarca() {
		return marca;
	}


	public void setMarca(String marca) {
		this.marca = marca;
	}


	public String getModelo() {
		return modelo;
	}


	public void setModelo(String modelo) {
		this.modelo = modelo;
	}


	public int getAnioLanzamiento() {
		return anioLanzamiento;
	}


	public void setAnioLanzamiento(int anioLanzamiento) {
		this.anioLanzamiento = anioLanzamiento;
	}


	public double getKilometraje() {
		return kilometraje;
	}


	public void setKilometraje(double kilometraje) {
		this.kilometraje = kilometraje;
	}


	public BigDecimal getValoracionDeMercado() {
		return valoracionDeMercado;
	}


	public void setValoracionDeMercado(BigDecimal valoracionDeMercado) {
		this.valoracionDeMercado = valoracionDeMercado;
	}


	public EstadoVehiculoEnum getEstado() {
		return estado;
	}


	public void setEstado(EstadoVehiculoEnum estado) {
		this.estado = estado;
	}


	public TransmisionVehiculoEnum getTipoTransmision() {
		return tipoTransmision;
	}


	public void setTipoTransmision(TransmisionVehiculoEnum tipoTransmision) {
		this.tipoTransmision = tipoTransmision;
	}


	public String getMatricula() {
		return matricula;
	}


	public static BigDecimal getPorcentajeSeguro() {
		return PORCENTAJE_SEGURO;
	}
	
	
	public abstract BigDecimal getPorcentajeDiario();
	public abstract TipoVehiculoEnum getTipoVehiculo();
	public abstract Number getAtributoEspecifico();
	public abstract void setAtributoEspecifico(Number atributo);
	
	public LinkedHashMap<String,String> obtenerDetalleVehiculo(){
		LinkedHashMap<String,String> DetalleVehiculo = new LinkedHashMap<>();
		DetalleVehiculo.put("Matricula", matricula);
		DetalleVehiculo.put("Marca",marca);
		DetalleVehiculo.put("Modelo", modelo);
		DetalleVehiculo.put("Año lanzamiento",String.valueOf(anioLanzamiento));
		DetalleVehiculo.put("Kilometraje",String.valueOf(kilometraje));
		DetalleVehiculo.put("Estado vehiculo",estado.toString());
		DetalleVehiculo.put("Tipo transmision", tipoTransmision.toString());
		return DetalleVehiculo;
	}
	
	/*
	 El estado no se evalua directamente ya que no viene de la UI, el estado predeterminado de cualquier vehiculo a la hora de ser creado
	 es disponible, y si se esta reconstruyendo el vehiculo a partir de los datos de la base de datos se presupone que el estado del vehiculo
	 es correcto, las validaciones sobre cuando y como cambiar el estado del vehiculo son pertenientes a logica de negocio y edicion de vehicu
	 los, no creacion, por eso aqui no hay un metodo que evalue si el estado del vehiculo es valido.
	  */
	public static ResultadoOperacion<Void> evaluarAtributosBase(DatosBaseVehiculo d){
		ResultadoOperacion<Void> res;
		if(!(res = longitudTextoEsValida(d.matricula(),7,"La matricula es obligatoria y debe ser de 7 caracteres"))
				.fueOperacionExitosa()) return res;
		
		if(!(res = longitudTextoEsValida(d.marca(),3,50,"La marca es obligatoria y debe estar entre 3 y 50 caracteres"))
				.fueOperacionExitosa()) return res;
		
		if(!(res = longitudTextoEsValida(d.modelo(),3,50,"El modelo es obligatorio y debe estar entre 3 y 50 caracteres"))
				.fueOperacionExitosa()) return res;
		
		if(!(res = anioLanzamientoEsValido(d.anioLanzamiento())).fueOperacionExitosa()) return res;
		
		if(!(res = valoracionDeMercadoEsValida(d.valoracionDeMercado())).fueOperacionExitosa()) return res;
		
		if(!(res = transmisionVehiculoEsValida(d.tipoTransmision())).fueOperacionExitosa()) return res;
		
		if(!(res = kilometrajeEsValido(d.kilometraje())).fueOperacionExitosa()) return res;
		
		return ResultadoOperacion.ok();
	}
	
	static private ResultadoOperacion<Void> longitudTextoEsValida(String texto, int longitudMinima,
			int longitudMaxima, String mensajeError){
		if(texto == null || texto.length() < longitudMinima || texto.length() > longitudMaxima) {
			return ResultadoOperacion.error(mensajeError);
		}
		return ResultadoOperacion.ok();
	}
	
	static private ResultadoOperacion<Void> longitudTextoEsValida(String texto, int longitudExactaRequerida, String mensajeError){
		if(texto == null || texto.length() != longitudExactaRequerida) return ResultadoOperacion.error(mensajeError);
		return ResultadoOperacion.ok();
	}
	
	static private ResultadoOperacion<Void> anioLanzamientoEsValido(int anioLanzamiento){
		int anioActual = LocalDate.now().getYear();
		if(anioLanzamiento < 1900 || anioLanzamiento > anioActual + 1) {
			return ResultadoOperacion.error("El año de lanzamiento debe estar entre 1900 y " + anioActual + 1);
		}
		return ResultadoOperacion.ok();
	}
	static private ResultadoOperacion<Void> valoracionDeMercadoEsValida(BigDecimal valoracionDeMercado){
		if(valoracionDeMercado == null || valoracionDeMercado.compareTo(BigDecimal.ZERO) == 0 || 
				valoracionDeMercado.compareTo(BigDecimal.ZERO) == -1) {
			return ResultadoOperacion.error("La valoracion de mercado debe ser mayor a 0");
		}
		return ResultadoOperacion.ok();
	}

	static private ResultadoOperacion<Void> transmisionVehiculoEsValida(TransmisionVehiculoEnum transmision){
		if(transmision == null) return ResultadoOperacion.error("Transmision invalida");
		return ResultadoOperacion.ok();
	}
	
	static private ResultadoOperacion<Void> kilometrajeEsValido(double kilometraje){
		if(kilometraje <= 0) return ResultadoOperacion.error("El kilometraje no puede ser negativo");
		return ResultadoOperacion.ok();
	}
	
	/*
	 * En general, todas estas validaciones podrian retornar un booleano en lugar de un objeto ResultadoOperacion, pero la clave esta en 
	 * que si retornaramos un booleano entonces no podriamos retornar el mensaje tambien. Java no tiene soporte para tuplas de manera nativa
	 * (hay que agregarlas como una libreria), asi que reutilizamos la clase ResultadoOperacion para este proposito.
	 * */
	
	
}
