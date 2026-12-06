package modelos;

import java.math.BigDecimal;
import java.util.LinkedHashMap;

import util.ResultadoOperacion;

public class Moto extends Vehiculo{
	private int cilindrada; //en cc
	private static final BigDecimal PORCENTAJE_DIARIO = new BigDecimal("0.0020");
	public Moto(DatosBaseVehiculo d,Number cilindrada) {
		super(d);
		this.cilindrada = cilindrada.intValue();
	}

	@Override
	public BigDecimal getPorcentajeDiario() {
		return PORCENTAJE_DIARIO;
	}

	@Override
	public TipoVehiculoEnum getTipoVehiculo() {
		return TipoVehiculoEnum.MOTO;
	}
	
	@Override
	public LinkedHashMap<String,String> obtenerDetalleVehiculo(){
		LinkedHashMap<String,String> detalleVehiculo = super.obtenerDetalleVehiculo();
		detalleVehiculo.put("Cilindrada", String.valueOf(cilindrada));
		return detalleVehiculo;
	}
	
	public static ResultadoOperacion<Void> evaluarCilindrada(Number cilindrada){
		if(!(cilindrada instanceof Integer)) return ResultadoOperacion.error("La cilindrada debe estar expresada en un numero entero");
		if(cilindrada.intValue() <= 0) return ResultadoOperacion.error("La cilindrada debe ser mayor a cero");
		return ResultadoOperacion.ok();
	}

	@Override
	public Number getAtributoEspecifico() {
		return cilindrada;
	}

	@Override
	public void setAtributoEspecifico(Number cilindrada) {
		this.cilindrada = cilindrada.intValue();
		
	}
	

}
