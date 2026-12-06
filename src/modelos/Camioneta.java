package modelos;

import java.math.BigDecimal;
import java.util.LinkedHashMap;

import util.ResultadoOperacion;

public class Camioneta extends Vehiculo{
	private static final BigDecimal PORCENTAJE_DIARIO = new BigDecimal("0.0025");
	private double capacidadCarga;
	public Camioneta(DatosBaseVehiculo d,Number capacidadCarga) {
		super(d);
		this.capacidadCarga = capacidadCarga.doubleValue();
	}

	@Override
	public BigDecimal getPorcentajeDiario() {
		return PORCENTAJE_DIARIO;
	}

	@Override
	public TipoVehiculoEnum getTipoVehiculo() {
		return TipoVehiculoEnum.CAMIONETA;
	}

	@Override
	public LinkedHashMap<String,String> obtenerDetalleVehiculo(){
		LinkedHashMap<String,String> detalleVehiculo = super.obtenerDetalleVehiculo();
		detalleVehiculo.put("Capacidad de carga", String.valueOf(capacidadCarga));
		return detalleVehiculo;
	}
	
	public static ResultadoOperacion<Void> evaluarCapacidadCarga(Number capacidadCarga){
		if(capacidadCarga.doubleValue() <= 0) return ResultadoOperacion.error("La capacidad de carga debe ser mayor a 0");
		return ResultadoOperacion.ok();
	}

	@Override
	public Number getAtributoEspecifico() {
		return capacidadCarga;
	}

	@Override
	public void setAtributoEspecifico(Number capacidadCarga) {
		this.capacidadCarga = capacidadCarga.doubleValue();
		
	}

}
