package modelos;

import java.math.BigDecimal;

import util.ResultadoOperacion;

public class Camioneta extends Vehiculo{
	private static final BigDecimal PORCENTAJE_DIARIO = new BigDecimal("0.0025");
	private double capacidadCarga;
	/*public Camioneta(String matricula, String marca, String modelo, int anioLanzamiento, double kilometraje,
			BigDecimal valoracionDeMercado, EstadoVehiculoEnum estado, TransmisionVehiculoEnum tipoTransmision) {
		super(matricula, marca, modelo, anioLanzamiento, kilometraje, valoracionDeMercado, estado, tipoTransmision);
	}*/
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
