package controladores;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import dao.VehiculoDAO;
import modelos.DatosBaseVehiculo;
import modelos.EstadoVehiculoEnum;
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
			Vehiculo nuevoVehiculo = tipoVehiculo.crear(d, datoAdicional);
			
		return vehiculoDAO.crear(nuevoVehiculo);
	}
	
	/*Tipo de vehiculo y matricula no cambian una vez creados*/
	public ResultadoOperacion<Void> actualizar(String matricula, String marca, String modelo, int anioLanzamiento, double kilometraje,
			BigDecimal valoracionDeMercado, EstadoVehiculoEnum estadoVehiculo, TransmisionVehiculoEnum tipoTransmision,
			TipoVehiculoEnum tipoVehiculo,Number atributoEspecifico){
		
		Vehiculo vehiculo = vehiculoDAO.obtener(matricula);
		if(vehiculo == null) return ResultadoOperacion.error("Vehiculo no encontrado");
		
		DatosBaseVehiculo d = new DatosBaseVehiculo(matricula, marca, modelo, anioLanzamiento, kilometraje, valoracionDeMercado,
				estadoVehiculo,tipoTransmision);
		
		ResultadoOperacion<Void> res;
		if(!(res = Vehiculo.evaluarAtributosBase(d)).fueOperacionExitosa()) return res;
		if(!(res = tipoVehiculo.evaluarAtributoEspecifico(atributoEspecifico)).fueOperacionExitosa()) return res;
		if(!(res = validarCambioDeEstado(vehiculo.getEstado(),estadoVehiculo)).fueOperacionExitosa()) return res;
		
		if(!vehiculo.getMarca().equals(marca) || !vehiculo.getModelo().equals(modelo) || vehiculo.getAnioLanzamiento() != anioLanzamiento
				|| vehiculo.getKilometraje() != kilometraje || vehiculo.getTipoTransmision() != tipoTransmision || 
				!vehiculo.getAtributoEspecifico().equals(atributoEspecifico)) {
			Vehiculo propuestaVehiculo = tipoVehiculo.crear(d, atributoEspecifico);
			return vehiculoDAO.actualizar(vehiculo, propuestaVehiculo);
		}
		/*Si no hubo cambios respecto al original no se retorna con error, simplemente se evita realizar la operacion en la base de
		 * datos*/
		return ResultadoOperacion.ok();
	}
	
	public ResultadoOperacion<Void> eliminar(String matricula){
		if(vehiculoDAO.eliminar(matricula) == null) return ResultadoOperacion.error("Matricula no existe");
		return ResultadoOperacion.ok();
	}
	
	public ResultadoOperacion<Vehiculo> obtener(String matricula){
		Vehiculo vehiculo;
		if((vehiculo = vehiculoDAO.obtener(matricula)) == null) return ResultadoOperacion.error("Vehiculo no encontrado");
		return ResultadoOperacion.ok(vehiculo);
	}
	
	public List<Vehiculo> obtenerTodos(){
		return vehiculoDAO.obtenerTodos();
	}
	
	public ResultadoOperacion<Void> matriculaEsUnica(String matricula){
		if((vehiculoDAO.obtener(matricula) != null)) return ResultadoOperacion.error("Matricula ya existe");
		return ResultadoOperacion.ok();
	}
	
	public ResultadoOperacion<Void> validarCambioDeEstado(EstadoVehiculoEnum estadoVehiculoActual, EstadoVehiculoEnum estadoVehiculoActualizado){
		if(estadoVehiculoActual != estadoVehiculoActualizado && estadoVehiculoActual == EstadoVehiculoEnum.ALQUILADO) {
			return ResultadoOperacion.error("No se puede cambiar el estado del vehiculo al estar alquilado");
		}
		return ResultadoOperacion.ok();
	}



}
