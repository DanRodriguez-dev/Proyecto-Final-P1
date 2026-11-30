package modelos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;


public class Alquiler{
	private static final BigDecimal ITBIS = new BigDecimal("0.18");
	private static final BigDecimal PORCENTAJE_PENALIDAD_DEVOLUCION_TARDIA = new BigDecimal("1.5");
	private int idAlquiler;
	private final Cliente cliente;
	private final Vehiculo vehiculo;
	private final LocalDate fechaInicioAlquiler;
	private final LocalDate fechaDevolucionPrevista;
	private LocalDate fechaDevolucion;
	private EstadoAlquilerEnum estadoAlquiler;
	
	private final BigDecimal valoracionDeMercadoAplicado;
	private final BigDecimal tarifaDiariaAplicada;
	private final BigDecimal seguroDiarioAplicado;
	
	private final BigDecimal porcentajeITBISAplicado;
	private final BigDecimal porcentajeDescuentoAplicado;
	private final BigDecimal factorPenalidadAplicado;
	
	private final BigDecimal totalTarifa;
	private final BigDecimal totalSeguro;
	private final BigDecimal montoDescuento;
	private BigDecimal montoPenalidad = BigDecimal.ZERO;
	private BigDecimal subtotal;
	private BigDecimal montoITBIS;
	private BigDecimal total;
	
	public Alquiler(Cliente cliente, Vehiculo vehiculo, LocalDate fechaInicioAlquiler, LocalDate fechaDevolucionPrevista) {
		this(0,cliente,vehiculo,fechaInicioAlquiler,fechaDevolucionPrevista,null,EstadoAlquilerEnum.ACTIVO,
				crearDatosAplicados(vehiculo,fechaInicioAlquiler,fechaDevolucionPrevista));
	}

	
	public Alquiler(int idAlquiler, Cliente cliente, Vehiculo vehiculo, LocalDate fechaInicioAlquiler, LocalDate fechaDevolucionPrevista,
			LocalDate fechaDevolucion, EstadoAlquilerEnum estadoAlquiler, AlquilerDatosAplicados datosAplicados) {
		this.idAlquiler = idAlquiler;
		this.cliente = cliente;
		this.vehiculo = vehiculo;
		this.fechaInicioAlquiler = fechaInicioAlquiler;
		this.fechaDevolucionPrevista = fechaDevolucionPrevista;
		this.fechaDevolucion = fechaDevolucion;
		this.estadoAlquiler = estadoAlquiler;
		
		this.valoracionDeMercadoAplicado = datosAplicados.valoracionDeMercadoAplicado();
		this.tarifaDiariaAplicada = datosAplicados.tarifaDiariaAplicada();
		this.seguroDiarioAplicado = datosAplicados.seguroDiarioAplicado();
		this.porcentajeITBISAplicado = datosAplicados.porcentajeITBISAplicado();
		this.porcentajeDescuentoAplicado = datosAplicados.porcentajeDescuentoAplicado();
		this.factorPenalidadAplicado = datosAplicados.factorPenalidadAplicado();
		
		long cantidadDias = calcularCantidadDias(fechaInicioAlquiler, fechaDevolucionPrevista);
		totalTarifa = calcularTotalTarifa(cantidadDias);
		totalSeguro = calcularTotalSeguro(cantidadDias);
		montoDescuento = calcularMontoDescuento();
		
		calcularMontosVariables();
		
	}
	
	private static AlquilerDatosAplicados crearDatosAplicados(Vehiculo vehiculo,LocalDate fechaInicioAlquiler,
			LocalDate fechaDevolucionPrevista) {
		long cantidadDias = calcularCantidadDias(fechaInicioAlquiler,fechaDevolucionPrevista);
		BigDecimal valoracionDeMercado = vehiculo.getValoracionDeMercado();
		BigDecimal tarifaDiariaAplicada = valoracionDeMercado.multiply(vehiculo.getPorcentajeDiario()).setScale(2,RoundingMode.HALF_UP);
		BigDecimal seguroDiarioAplicado = valoracionDeMercado.multiply(Vehiculo.getPorcentajeSeguro()).setScale(2,RoundingMode.HALF_UP);
		BigDecimal porcentajeITBISAplicado = ITBIS;
		BigDecimal porcentajeDescuentoAplicado = obtenerPorcentajeDescuento(cantidadDias);
		BigDecimal factorPenalidadAplicado = PORCENTAJE_PENALIDAD_DEVOLUCION_TARDIA;
		
		return new AlquilerDatosAplicados(valoracionDeMercado,tarifaDiariaAplicada,seguroDiarioAplicado,porcentajeITBISAplicado,
				porcentajeDescuentoAplicado,factorPenalidadAplicado);
	}
	
	static long calcularCantidadDias(LocalDate fechaInicioAlquiler, LocalDate fechaDevolucionPrevista) {
		return Math.max(1, ChronoUnit.DAYS.between(fechaInicioAlquiler, fechaDevolucionPrevista));
	}
	
	static BigDecimal obtenerPorcentajeDescuento(long dias) {
		if(dias >= 30) return new BigDecimal("0.20");
		if(dias >= 7) return new BigDecimal("0.10");
		return BigDecimal.ZERO;
	}
	
	BigDecimal calcularMontoDescuento() {
		return totalTarifa.multiply(porcentajeDescuentoAplicado).setScale(2,RoundingMode.HALF_UP);
	}
	
	BigDecimal calcularMontoPenalidad(LocalDate fechaDevolucion) {
		if(fechaDevolucion !=null && fechaDevolucion.isAfter(fechaDevolucionPrevista)) {
			long diasDeRetraso = ChronoUnit.DAYS.between(fechaDevolucionPrevista, fechaDevolucion);
			return this.tarifaDiariaAplicada.multiply(factorPenalidadAplicado).multiply(BigDecimal.valueOf(diasDeRetraso))
					.setScale(2,RoundingMode.HALF_UP);
		}
		return new BigDecimal("0");
	}
	
	BigDecimal calcularTotalTarifa(long cantidadDias) {
		return tarifaDiariaAplicada.multiply(BigDecimal.valueOf(cantidadDias)).setScale(2,RoundingMode.HALF_UP);
	}
	BigDecimal calcularTotalSeguro(long cantidadDias) {
		return seguroDiarioAplicado.multiply(BigDecimal.valueOf(cantidadDias)).setScale(2,RoundingMode.HALF_UP);
	}
	
	BigDecimal calcularSubtotal(BigDecimal montoPenalidad) {
		return totalTarifa.subtract(montoDescuento).add(totalSeguro).add(montoPenalidad);
	}
	
	BigDecimal calcularMontoITBIS(BigDecimal subtotal) {
		return subtotal.multiply(porcentajeITBISAplicado).setScale(2,RoundingMode.HALF_UP);
	}

	BigDecimal calcularTotal(BigDecimal subtotal,BigDecimal montoITBIS) {
		return subtotal.add(montoITBIS);
	}
	

	void calcularMontosVariables() {
		montoPenalidad = calcularMontoPenalidad(fechaDevolucion);
		subtotal = calcularSubtotal(montoPenalidad);
		montoITBIS = calcularMontoITBIS(subtotal);
		total = calcularTotal(subtotal,montoITBIS);
	}
	
	public void finalizarAlquiler(LocalDate fechaDevolucion) {
		this.fechaDevolucion = fechaDevolucion;
		calcularMontosVariables();
		this.estadoAlquiler = EstadoAlquilerEnum.FINALIZADO;
	}
	
	public LinkedHashMap<String,BigDecimal> obtenerDesglose(){
		return obtenerDesglose(fechaDevolucion);
	}
	
	public LinkedHashMap<String,BigDecimal> obtenerDesglose(LocalDate fechaDevolucion){
		BigDecimal montoPenalidad = calcularMontoPenalidad(fechaDevolucion);
		BigDecimal subtotal = calcularSubtotal(montoPenalidad);
		BigDecimal montoITBIS = calcularMontoITBIS(subtotal);
		BigDecimal total = calcularTotal(subtotal,montoITBIS);
		
		LinkedHashMap<String,BigDecimal> desglose = new LinkedHashMap<>();
		desglose.put("Valoracion de mercado", valoracionDeMercadoAplicado);
		desglose.put("Tarifa", totalTarifa);
		desglose.put("Descuento", montoDescuento);
		desglose.put("Seguro", totalSeguro);
		desglose.put("Cargo por retraso", montoPenalidad);
		desglose.put("Subtotal", subtotal);
		desglose.put("ITBIS", montoITBIS);
		desglose.put("Total", total);
		return desglose;
	}
	

	public int getIdAlquiler() { 
	return idAlquiler; 
	}
	public void setIdAlquiler(int idAlquiler) {
		if(this.idAlquiler != 0) throw new IllegalStateException("No se puede reasignar el ID despues de la creacion");
		this.idAlquiler = idAlquiler;
	}
	public Cliente getCliente() { 
		return cliente; 
	}
	public Vehiculo getVehiculo() { 
		return vehiculo; 
	}
	public LocalDate getFechaInicioAlquiler() { 
		return fechaInicioAlquiler; 
	}
	public LocalDate getFechaDevolucionPrevista() { 
		return fechaDevolucionPrevista; 
	}
	public LocalDate getFechaDevolucion() { 
		return fechaDevolucion; 
	}
	public EstadoAlquilerEnum getEstadoAlquiler() { 
		return estadoAlquiler; 
	}


	public BigDecimal getValoracionDeMercadoAplicado() { 
		return valoracionDeMercadoAplicado; 
	}
	public BigDecimal getTarifaDiariaAplicada() { 
		return tarifaDiariaAplicada; 
	}
	public BigDecimal getSeguroDiarioAplicado() { 
		return seguroDiarioAplicado;
	}
	public BigDecimal getPorcentajeITBISAplicado() { 
		return porcentajeITBISAplicado;
	}
	public BigDecimal getPorcentajeDescuentoAplicado() { 
		return porcentajeDescuentoAplicado;
	}
	public BigDecimal getFactorPenalidadAplicado() { 
		return factorPenalidadAplicado;
	}


	public BigDecimal getTotalTarifa() { 
		return totalTarifa; 
	}
	public BigDecimal getTotalSeguro() { 
		return totalSeguro;
	}
	public BigDecimal getMontoDescuento() {
		return montoDescuento;
	}


	public BigDecimal getMontoPenalidad() {
		return montoPenalidad; 
	}
	public BigDecimal getSubtotal() {
		return subtotal; 
	}
	public BigDecimal getMontoITBIS() { 
		return montoITBIS;
	}
	public BigDecimal getTotal() { 
		return total; 
	}
	
}