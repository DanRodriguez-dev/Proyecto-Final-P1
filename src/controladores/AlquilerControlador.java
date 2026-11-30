package controladores;

import java.time.LocalDate;

import dao.AlquilerDAO;
import modelos.Alquiler;
import modelos.Cliente;
import modelos.EstadoAlquilerEnum;
import modelos.EstadoVehiculoEnum;
import modelos.Vehiculo;
import util.ResultadoOperacion;

public class AlquilerControlador {
	private final AlquilerDAO alquilerDAO;
	
	public AlquilerControlador(AlquilerDAO alquilerDAO) {
		this.alquilerDAO = alquilerDAO;
	}
	
	public ResultadoOperacion<Void> crear(Cliente cliente, Vehiculo vehiculo, LocalDate fechaInicioAlquiler, LocalDate fechaDevolucionPrevista){
		ResultadoOperacion<Void> res;
		if(!(res = fechasSonValidas(fechaInicioAlquiler,fechaDevolucionPrevista)).fueOperacionExitosa())
			return res;
		if(!(res = clienteEsValido(cliente,fechaInicioAlquiler,fechaDevolucionPrevista)).fueOperacionExitosa()) return res;
		if(!(res = vehiculoEsValido(vehiculo)).fueOperacionExitosa()) return res;

		Alquiler alquiler = new Alquiler(cliente,vehiculo,fechaInicioAlquiler,fechaDevolucionPrevista);
		
		return alquilerDAO.crear(alquiler);
	}
	
	public ResultadoOperacion<Void> finalizar(Alquiler alquiler, LocalDate fechaDevolucionReal){
		if(alquiler == null || alquiler.getEstadoAlquiler() != EstadoAlquilerEnum.ACTIVO) 
			return ResultadoOperacion.error("El alquiler no existe o no esta activo");
		if(fechaDevolucionReal.isBefore(alquiler.getFechaInicioAlquiler())) 
			return ResultadoOperacion.error("La fecha de devolucion no puede ser anterior a la fecha de inicio de alquiler");
		
		return null;
	}
	
	ResultadoOperacion<Void> clienteEsValido(Cliente cliente, LocalDate fechaInicioAlquiler,LocalDate fechaDevolucionPrevista){
		if(cliente == null) return ResultadoOperacion.error("El cliente no existe");
		if(cliente.getVencimientoLicencia().isBefore(fechaInicioAlquiler) || cliente.getVencimientoLicencia().isBefore(fechaDevolucionPrevista))
			return ResultadoOperacion.error("La licencia no puede vencer antes del inicio o termino del alquiler");
		return ResultadoOperacion.ok();
	}
	
	ResultadoOperacion<Void> vehiculoEsValido(Vehiculo vehiculo){
		if(vehiculo == null) return ResultadoOperacion.error("El vehiculo no existe");
		if(vehiculo.getEstado() != EstadoVehiculoEnum.DISPONIBLE) return ResultadoOperacion.error("No se puede alquilar un vehiculo que no esta disponible");
		return ResultadoOperacion.ok();
	}
	
	ResultadoOperacion<Void> fechasSonValidas(LocalDate fechaInicioAlquiler, LocalDate fechaDevolucionPrevista){
		
		if(fechaInicioAlquiler == null || fechaDevolucionPrevista == null) return ResultadoOperacion.error("Las fechas son obligatorias");
		if(fechaInicioAlquiler.isAfter(fechaDevolucionPrevista)) return ResultadoOperacion.error
				("La fecha de inicio no puede ser posterior a la fecha de devolucion");
		return ResultadoOperacion.ok();
	}
	

}
