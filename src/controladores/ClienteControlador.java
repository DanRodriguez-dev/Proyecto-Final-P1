package controladores;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import dao.AlquilerDAO;
import dao.ClienteDAO;
import modelos.Alquiler;
import modelos.Cliente;
import modelos.EstadoAlquilerEnum;
import modelos.EstadoClienteEnum;
import modelos.Vehiculo;
import util.ResultadoOperacion;

public class ClienteControlador {
	private final ClienteDAO clienteDAO;
	private final AlquilerDAO alquilerDAO;
	
	public ClienteControlador(ClienteDAO clienteDAO,AlquilerDAO alquilerDAO) {
		this.clienteDAO = clienteDAO;
		this.alquilerDAO = alquilerDAO;
	}
	
	
	public ResultadoOperacion<Void> crear(String cedula, String nombres, String apellidos, String correo, String numeroTelefonico, String numeroLicenciaConducir,
			LocalDate vencimientoLicencia, EstadoClienteEnum estadoCliente) {
		ResultadoOperacion<Void> res;
		if(!(res = Cliente.evaluarDatosBase(cedula, nombres, apellidos, correo, numeroTelefonico,
				numeroLicenciaConducir, vencimientoLicencia))
				.fueOperacionExitosa()) return res;
		if(!(res = cedulaEsUnica(cedula)).fueOperacionExitosa()) return res;
		if(!(res = licenciaDeConducirSigueVigente(vencimientoLicencia)).fueOperacionExitosa()) return res;
		
		Cliente cliente = new Cliente(cedula, nombres, apellidos, correo, numeroTelefonico, numeroLicenciaConducir, vencimientoLicencia, estadoCliente);
		
		return clienteDAO.crear(cliente);
	}
	//El numero de licencia y cedula no se actualizan
	//El estado del cliente se cambia a inactivo al eliminar y se reactiva mediante un metodo especifico
	public ResultadoOperacion<Void> actualizar(String cedula, String nombres,String apellidos, String correo, String numeroTelefonico, String numeroLicenciaConducir,
			LocalDate vencimientoLicencia) {
		
		Cliente clienteActual;
		if((clienteActual = clienteDAO.obtener(cedula)) == null) return ResultadoOperacion.error("Cliente inexistente");
		ResultadoOperacion<Void> res;
		if(!(res = Cliente.evaluarDatosBase(cedula, nombres, apellidos, correo, numeroTelefonico,
				numeroLicenciaConducir, vencimientoLicencia))
				.fueOperacionExitosa()) return res;
		
		if(!nombres.equals(clienteActual.getNombres()) || !apellidos.equals(clienteActual.getApellidos()) || 
				!correo.equals(clienteActual.getCorreo()) || !numeroTelefonico.equals(clienteActual.getNumeroTelefonico()) ||
				!vencimientoLicencia.isEqual(clienteActual.getVencimientoLicencia()) ) {
			Cliente clienteActualizado = new Cliente(cedula, nombres, apellidos, correo, numeroTelefonico,
					numeroLicenciaConducir, vencimientoLicencia, EstadoClienteEnum.ACTIVO);
			
			return clienteDAO.actualizar(clienteActual, clienteActualizado);
		}
		return ResultadoOperacion.ok();
	}
		
	
	public ResultadoOperacion<Void> eliminar(String cedula) {
		ResultadoOperacion<Cliente> res;
		if(!(res = obtener(cedula)).fueOperacionExitosa()) return ResultadoOperacion.error(res.getMensajeOperacion());
		if(clienteTieneAlquileres(cedula,false)) return ResultadoOperacion.error("No se puede eliminar un cliente con alquileres"
				+ " activos y/o historicos");
		return clienteDAO.eliminar(cedula);
	}
	
	public ResultadoOperacion<Void> habilitar(String cedula){
		Cliente cliente;
		ResultadoOperacion<Cliente> res;
		if(!(res = obtener(cedula)).fueOperacionExitosa()) return ResultadoOperacion.error(res.getMensajeOperacion());
		cliente = res.getDatoGenerado();	
		if(cliente.getEstadoCliente() != EstadoClienteEnum.INACTIVO) return ResultadoOperacion.error("El cliente ya se encuentra activo");
		return clienteDAO.habilitar(cedula);
		}
	
	public ResultadoOperacion<Void> deshabilitar(String cedula){
		ResultadoOperacion<Cliente> res;
		if(!(res = obtener(cedula)).fueOperacionExitosa()) return ResultadoOperacion.error(res.getMensajeOperacion());
		Cliente cliente = res.getDatoGenerado();
		if(cliente.getEstadoCliente() == EstadoClienteEnum.INACTIVO) return ResultadoOperacion.error("Cliente ya se encuentra inactivo");
		return clienteDAO.deshabilitar(cedula);
	}
	
	public ResultadoOperacion<Cliente> obtener(String cedula) {
		Cliente cliente;
		if((cliente = clienteDAO.obtener(cedula)) == null) return ResultadoOperacion.error("No se encontro cliente con cedula especificada");
		return ResultadoOperacion.ok(cliente);
	}
	public List<Cliente> obtenerTodos() {
		return clienteDAO.obtenerTodos();
	}

	private ResultadoOperacion<Void> cedulaEsUnica(String cedula) {
		if(clienteDAO.obtener(cedula) != null) return ResultadoOperacion.error("Cedula ya existe");
		return ResultadoOperacion.ok();
	}
	
	private ResultadoOperacion<Void> licenciaDeConducirSigueVigente(LocalDate vencimientoLicencia){
		if(LocalDate.now().isAfter(vencimientoLicencia)) return ResultadoOperacion.error("La licencia de conducir debe estar vigente");
		return ResultadoOperacion.ok();
	}
	
	public boolean clienteTieneAlquileres(String cedula) {
		List<Alquiler> listaAlquileres = alquilerDAO.obtenerTodos();
		for(Alquiler alquiler : listaAlquileres) {
			if(alquiler.getCliente().getCedula().equals(cedula)) return true;
		}
		return false;
	}
	
	public boolean clienteTieneAlquileres(String cedula,boolean soloActivos) {
		if(!soloActivos) return clienteTieneAlquileres(cedula);
		
		List<Alquiler> listaAlquileres = alquilerDAO.obtenerTodos();
		for(Alquiler alquiler : listaAlquileres) {
			if(alquiler.getCliente().getCedula().equals(cedula) && alquiler.getEstadoAlquiler() == EstadoAlquilerEnum.ACTIVO) return true;
		}
		return false;
	}

	
}
