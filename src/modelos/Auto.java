package modelos;

import java.math.BigDecimal;
import java.util.LinkedHashMap;

import util.ResultadoOperacion;

public class Auto extends Vehiculo{
	private static final BigDecimal PORCENTAJE_DIARIO = new BigDecimal("0.0015");
	private int cantidadPuertas;
	
	/*public Auto(String matricula, String marca, String modelo, int anioLanzamiento, double kilometraje,
			BigDecimal valoracionDeMercado, EstadoVehiculoEnum estado, TransmisionVehiculoEnum tipoTransmision,int cantidadPuertas) {
		super(matricula, marca, modelo, anioLanzamiento, kilometraje, valoracionDeMercado, estado, tipoTransmision);
		this.cantidadPuertas = cantidadPuertas;
	}*/
	
	public Auto(DatosBaseVehiculo d,Number cantidadDePuertas) {
		super(d);
		this.cantidadPuertas = cantidadDePuertas.intValue();
	}
	
	@Override
	public BigDecimal getPorcentajeDiario() {
		return PORCENTAJE_DIARIO;
	}

	@Override
	public TipoVehiculoEnum getTipoVehiculo() {
		return TipoVehiculoEnum.AUTO;
	}
	
	@Override
	public LinkedHashMap<String,String> obtenerDetalleVehiculo(){
		LinkedHashMap<String,String> detalleVehiculo = super.obtenerDetalleVehiculo();
		detalleVehiculo.put("Cantidad de puertas", String.valueOf(cantidadPuertas));
		return detalleVehiculo;
	}
	
	public static ResultadoOperacion<Void> evaluarCantidadPuertas(Number cantidadPuertas){
		if(!(cantidadPuertas instanceof Integer)) return ResultadoOperacion.error("La cantidad de puertas debe ser un numero entero");
		
		if(cantidadPuertas.intValue() < 2 || cantidadPuertas.intValue() > 6) return ResultadoOperacion.error("La cantidad de puertas debe estar entre 2 y 6");
		return ResultadoOperacion.ok();
	}

	@Override
	public Number getAtributoEspecifico() {
		return cantidadPuertas;
	}

	@Override
	public void setAtributoEspecifico(Number cantidadPuertas) {
		this.cantidadPuertas = cantidadPuertas.intValue();
		
	}

}
