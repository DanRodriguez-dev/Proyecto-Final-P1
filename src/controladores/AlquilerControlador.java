package controladores;

import java.util.List;
import java.time.LocalDate;

import dao.AlquilerDAO;
import dao.ClienteDAO;
import dao.VehiculoDAO;
import modelos.Alquiler;
import modelos.Cliente;
import modelos.EstadoAlquilerEnum;
import modelos.EstadoClienteEnum;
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
	
	public ResultadoOperacion<Void> eliminar(int idAlquiler){
		ResultadoOperacion<Alquiler> res;
		if(!(res = obtener(idAlquiler)).fueOperacionExitosa()) return ResultadoOperacion.error(res.getMensajeOperacion());
		if(res.getDatoGenerado().getEstadoAlquiler() != EstadoAlquilerEnum.FINALIZADO) return ResultadoOperacion.error("No se puede eliminar un alquiler no finalizado");
		return alquilerDAO.eliminar(idAlquiler);
	}
	
	public ResultadoOperacion<Void> finalizar(int idAlquiler, LocalDate fechaDevolucionReal){
		Alquiler alquiler = alquilerDAO.obtener(idAlquiler);
		if(alquiler == null || alquiler.getEstadoAlquiler() != EstadoAlquilerEnum.ACTIVO) 
			return ResultadoOperacion.error("El alquiler no existe o no esta activo");
		if(fechaDevolucionReal == null) return ResultadoOperacion.error("La fecha de devolucion es obligatoria");
		if(fechaDevolucionReal.isBefore(alquiler.getFechaInicioAlquiler())) 
			return ResultadoOperacion.error("La fecha de devolucion no puede ser anterior a la fecha de inicio de alquiler");
		
		return alquilerDAO.finalizar(idAlquiler, fechaDevolucionReal);
	}
	
	ResultadoOperacion<Void> clienteEsValido(Cliente cliente, LocalDate fechaInicioAlquiler,LocalDate fechaDevolucionPrevista){
		if(cliente == null) return ResultadoOperacion.error("El cliente no existe");
		if(cliente.getEstadoCliente() == EstadoClienteEnum.INACTIVO) return ResultadoOperacion.error("El cliente esta inactivo");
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
	
	ResultadoOperacion<Alquiler> obtener(int idAlquiler){
		Alquiler alquiler;
		if((alquiler = alquilerDAO.obtener(idAlquiler)) == null) return ResultadoOperacion.error("Alquiler no encontrado");
		return ResultadoOperacion.ok(alquiler);
	}
	
	public List<Alquiler> obtenerTodos(){
		return alquilerDAO.obtenerTodos();
	}
	

}