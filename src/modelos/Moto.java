package modelos;

import java.math.BigDecimal;

import util.ResultadoOperacion;

public class Moto extends Vehiculo{
	private int cilindrada; //en cc
	private static final BigDecimal PORCENTAJE_DIARIO = new BigDecimal("0.0020");
	/*public Moto(String matricula, String marca, String modelo, int anioLanzamiento, double kilometraje,
			BigDecimal valoracionDeMercado, EstadoVehiculoEnum estado, TransmisionVehiculoEnum tipoTransmision,int cilindraje) {
		super(matricula, marca, modelo, anioLanzamiento, kilometraje, valoracionDeMercado, estado, tipoTransmision);
		this.cilindraje = cilindraje;
	}*/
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
