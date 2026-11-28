package modelos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;

public class Alquiler {
	private static final BigDecimal ITBIS = new BigDecimal("0.18");
	private static final BigDecimal PORCENTAJE_PENALIDAD_DEVOLUCION_TARDIA = new BigDecimal("1.5");
	private int idAlquiler;
	private Cliente cliente;
	private Vehiculo vehiculo;
	private LocalDate fechaInicioAlquiler;
	private LocalDate fechaDevolucionPrevista;
	private LocalDate fechaDevolucion;
	private EstadoAlquilerEnum estadoAlquiler;
	
	private final BigDecimal valoracionDeMercadoAplicado;
	private final BigDecimal tarifaDiariaAplicada;
	private final BigDecimal seguroDiarioAplicado;

	private final BigDecimal porcentajeITBISAplicado;
	private final BigDecimal porcentajeDescuentoAplicado;
	
	private final BigDecimal totalTarifa;
	private final BigDecimal totalSeguro;
	private final BigDecimal montoDescuento;
	private BigDecimal montoPenalidad = new BigDecimal("0");
	private BigDecimal subtotal;
	private BigDecimal montoITBIS;
	private BigDecimal total;
	
	public Alquiler(Cliente cliente, Vehiculo vehiculo, LocalDate fechaInicioAlquiler, LocalDate fechaDevolucionPrevista) {
		this.cliente = cliente;
		this.vehiculo = vehiculo;
		this.estadoAlquiler = EstadoAlquilerEnum.ACTIVO;
		this.fechaInicioAlquiler = fechaInicioAlquiler;
		this.fechaDevolucionPrevista = fechaDevolucionPrevista;
		this.porcentajeITBISAplicado = ITBIS;
		this.valoracionDeMercadoAplicado = vehiculo.getValoracionDeMercado();
		
		long cantidadDias = calcularCantidadDias();
		
		tarifaDiariaAplicada = valoracionDeMercadoAplicado.multiply(vehiculo.getPorcentajeDiario())
				.setScale(2,RoundingMode.HALF_UP);
		seguroDiarioAplicado = valoracionDeMercadoAplicado.multiply(Vehiculo.getPorcentajeSeguro())
				.setScale(2,RoundingMode.HALF_UP);
		
		porcentajeDescuentoAplicado = obtenerPorcentajeDescuento(cantidadDias);
		totalTarifa = calcularTotalTarifa(cantidadDias);
		totalSeguro = calcularTotalSeguro(cantidadDias);
		montoDescuento = calcularMontoDescuento();
		
		calcularMontosVariables();
	}
	
	long calcularCantidadDias() {
		return Math.max(1, ChronoUnit.DAYS.between(fechaInicioAlquiler, fechaDevolucionPrevista)); /*No inclusive, se asume que el cliente devuelve el
		 vehiculo antes de x hora del dia de entrega, no a la hora que quiera del dia de entrega*/
	}
	BigDecimal obtenerPorcentajeDescuento(long dias) {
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
			return this.tarifaDiariaAplicada.multiply(PORCENTAJE_PENALIDAD_DEVOLUCION_TARDIA).multiply(BigDecimal.valueOf(diasDeRetraso))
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
	
	
	LinkedHashMap<String,BigDecimal> obtenerDesglose(){
		return obtenerDesglose(fechaDevolucion);
	}
	
	LinkedHashMap<String,BigDecimal> obtenerDesglose(LocalDate fechaDevolucion){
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
		return tarifaDiariaAplicada; }
	public BigDecimal getSeguroDiarioAplicado() { 
		return seguroDiarioAplicado;
	}
	public BigDecimal getPorcentajeITBISAplicado() { 
		return porcentajeITBISAplicado;
		}
	public BigDecimal getPorcentajeDescuentoAplicado() { 
		return porcentajeDescuentoAplicado;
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
