package controladores;

import java.math.BigDecimal;
import java.time.LocalDate;

import dao.VehiculoDAO;
import modelos.DatosBaseVehiculo;
import modelos.EstadoVehiculoEnum;
import modelos.FabricaVehiculo;
import modelos.TipoVehiculoEnum;
import modelos.TransmisionVehiculoEnum;
import modelos.Vehiculo;
import util.ResultadoOperacion;

public class VehiculoControlador {
	private final VehiculoDAO vehiculoDAO;
	public VehiculoControlador(VehiculoDAO vehiculoDAO) {
		this.vehiculoDAO = vehiculoDAO;
	}
	
	public ResultadoOperacion<Void> crear(String matricula, String marca, String modelo, int anioLanzamiento, double kilometraje, 
			BigDecimal valoracionDeMercado, TransmisionVehiculoEnum tipoTransmision,
			TipoVehiculoEnum tipoVehiculo,Number datoAdicional) {
		
			ResultadoOperacion<Void> res;
			EstadoVehiculoEnum estado = EstadoVehiculoEnum.DISPONIBLE;
			//El estado inicial siempre es disponible cuando se esta creando durante la ejecucion
			DatosBaseVehiculo d = new DatosBaseVehiculo(matricula, marca, modelo, anioLanzamiento, kilometraje,
					valoracionDeMercado,estado,tipoTransmision);
			
			if(!(res = Vehiculo.evaluarAtributosBase(d)).fueOperacionExitosa()) return res;
			if(!(res = tipoVehiculo.evaluarAtributoEspecifico(datoAdicional)).fueOperacionExitosa()) return res;
			if(!(res = matriculaEsUnica(matricula)).fueOperacionExitosa()) return res;
			
		return null;
	}
	/*Tipo de vehiculo y matricula no cambian una vez creados*/
	public ResultadoOperacion<Void> actualizar(String matricula, String marca, String modelo, int anioLanzamiento, double kilometraje,
			BigDecimal valoracionDeMercado, EstadoVehiculoEnum estadoVehiculo, TransmisionVehiculoEnum tipoTransmision,
			TipoVehiculoEnum tipoVehiculo,Number atributoEspecifico){
		
		Vehiculo vehiculo = vehiculoDAO.obtener(matricula).getDatoGenerado();
		if(vehiculo == null) return ResultadoOperacion.error("Vehiculo no encontrado");
		
		DatosBaseVehiculo d = new DatosBaseVehiculo(matricula, marca, modelo, anioLanzamiento, kilometraje, valoracionDeMercado,
				estadoVehiculo,tipoTransmision);
		
		ResultadoOperacion<Void> res;
		if(!(res = Vehiculo.evaluarAtributosBase(d)).fueOperacionExitosa()) return res;
		if(!(res = tipoVehiculo.evaluarAtributoEspecifico(atributoEspecifico)).fueOperacionExitosa()) return res;
		
		boolean huboCambios = false;
		if(!vehiculo.getMarca().equals(marca) || !vehiculo.getModelo().equals(modelo) || vehiculo.getAnioLanzamiento() != anioLanzamiento
				|| vehiculo.getKilometraje() != kilometraje || vehiculo.getTipoTransmision() != tipoTransmision || 
				vehiculo.getAtributoEspecifico() != atributoEspecifico) huboCambios = true;
		
		return null;
	}
	
	public ResultadoOperacion<Void> matriculaEsUnica(String matricula){
		if((vehiculoDAO.obtener(matricula) != null)) return ResultadoOperacion.error("Matricula existente");
		return ResultadoOperacion.ok();
	}



}
