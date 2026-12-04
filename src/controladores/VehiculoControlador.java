package controladores;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import dao.AlquilerDAO;
import dao.VehiculoDAO;
import modelos.Alquiler;
import modelos.DatosBaseVehiculo;
import modelos.EstadoAlquilerEnum;
import modelos.EstadoVehiculoEnum;
import modelos.TipoVehiculoEnum;
import modelos.TransmisionVehiculoEnum;
import modelos.Vehiculo;
import util.ResultadoOperacion;

public class VehiculoControlador {
	private final VehiculoDAO vehiculoDAO;
	private final AlquilerDAO alquilerDAO;
	
	public VehiculoControlador(VehiculoDAO vehiculoDAO, AlquilerDAO alquilerDAO) {
		this.vehiculoDAO = vehiculoDAO;
		this.alquilerDAO = alquilerDAO;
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
		if(vehiculo.getTipoVehiculo() != tipoVehiculo) return ResultadoOperacion.error("El tipo de vehiculo no puede cambiar");
		
		DatosBaseVehiculo d = new DatosBaseVehiculo(matricula, marca, modelo, anioLanzamiento, kilometraje, valoracionDeMercado,
				estadoVehiculo,tipoTransmision);
		
		ResultadoOperacion<Void> res;
		if(!(res = Vehiculo.evaluarAtributosBase(d)).fueOperacionExitosa()) return res;
		if(!(res = tipoVehiculo.evaluarAtributoEspecifico(atributoEspecifico)).fueOperacionExitosa()) return res;
		if(!(res = validarCambioDeEstado(vehiculo.getEstado(),estadoVehiculo)).fueOperacionExitosa()) return res;
		if(!(res = kilometrajeEsValido(vehiculo.getKilometraje(),kilometraje)).fueOperacionExitosa()) return res;
		
		if(!vehiculo.getMarca().equals(marca) || !vehiculo.getModelo().equals(modelo) || vehiculo.getAnioLanzamiento() != anioLanzamiento
				|| vehiculo.getKilometraje() != kilometraje || vehiculo.getTipoTransmision() != tipoTransmision || 
				vehiculo.getAtributoEspecifico().doubleValue() != atributoEspecifico.doubleValue()
				|| vehiculo.getEstado() != estadoVehiculo || vehiculo.getValoracionDeMercado().compareTo(valoracionDeMercado) != 0) {
			Vehiculo propuestaVehiculo = tipoVehiculo.crear(d, atributoEspecifico);
			return vehiculoDAO.actualizar(vehiculo, propuestaVehiculo);
		}
		/*Si no hubo cambios respecto al original no se retorna con error, simplemente se evita realizar la operacion en la base de
		 * datos*/
		return ResultadoOperacion.ok();
	}
	
	public ResultadoOperacion<Void> eliminar(String matricula){
		ResultadoOperacion<Vehiculo> res;
		if(!(res = obtener(matricula)).fueOperacionExitosa()) return ResultadoOperacion.error(res.getMensajeOperacion());
		if(vehiculoTieneAlquileres(matricula,false)) 
			return ResultadoOperacion.error("No se puede eliminar un vehiculo con alquileres actuales y/o historicos"); 
		return vehiculoDAO.eliminar(matricula);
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
		if(estadoVehiculoActualizado == EstadoVehiculoEnum.ALQUILADO) 
			return ResultadoOperacion.error("No se puede cambiar el estado a alquilado manualmente");
		if(estadoVehiculoActual != estadoVehiculoActualizado && estadoVehiculoActual == EstadoVehiculoEnum.ALQUILADO) {
			return ResultadoOperacion.error("No se puede cambiar el estado del vehiculo al estar alquilado");
		}
		return ResultadoOperacion.ok();
	}
	private ResultadoOperacion<Void> kilometrajeEsValido(double kilometrajeActual,double kilometrajeActualizado) { 
		if(kilometrajeActualizado < kilometrajeActual) return ResultadoOperacion.error("El kilometraje no puede disminuir");
		return ResultadoOperacion.ok();
	}

	public boolean vehiculoTieneAlquileres(String matricula, boolean soloActivos) {
		if(!soloActivos) return vehiculoTieneAlquileres(matricula);
		
		List<Alquiler> listaAlquileres = alquilerDAO.obtenerTodos();
		for(Alquiler alquiler: listaAlquileres) {
			if(alquiler.getVehiculo().getMatricula().equals(matricula) 
					&& alquiler.getEstadoAlquiler() == EstadoAlquilerEnum.ACTIVO) return true;
		}
		return false;
	}
	public boolean vehiculoTieneAlquileres(String matricula) {
		List<Alquiler> listaAlquileres = alquilerDAO.obtenerTodos();
		for(Alquiler alquiler: listaAlquileres) {
			if(alquiler.getVehiculo().getMatricula().equals(matricula)) return true;
		}
		return false;
	}

}