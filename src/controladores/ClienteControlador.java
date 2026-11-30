package controladores;

import java.time.LocalDate;
import java.util.List;

import dao.ClienteDAO;
import modelos.Cliente;
import util.ResultadoOperacion;

public class ClienteControlador {
	private final ClienteDAO clienteDAO;
	
	public ClienteControlador(ClienteDAO clienteDAO) {
		this.clienteDAO = clienteDAO;
	}
	
	
	public ResultadoOperacion<Void> crear(String cedula, String nombres, String apellidos, String correo, String numeroTelefonico, String numeroLicenciaConducir,
			LocalDate vencimientoLicencia) {
		ResultadoOperacion<Void> res;
		if(!(res = Cliente.evaluarDatosBase(cedula, nombres, apellidos, correo, numeroTelefonico,
				numeroLicenciaConducir, vencimientoLicencia))
				.fueOperacionExitosa()) return res;
		if(!(res = cedulaEsUnica(cedula)).fueOperacionExitosa()) return res;
		if(!(res = licenciaDeConducirSigueVigente(vencimientoLicencia)).fueOperacionExitosa()) return res;
		
		Cliente cliente = new Cliente(cedula, nombres, apellidos, correo, numeroTelefonico, numeroLicenciaConducir, vencimientoLicencia);
		
		return clienteDAO.crear(cliente);
	}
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
				!numeroLicenciaConducir.equals(clienteActual.getNumeroLicenciaConducir()) || 
				!vencimientoLicencia.isEqual(clienteActual.getVencimientoLicencia()) ) {
			Cliente clienteActualizado = new Cliente(cedula, nombres, apellidos, correo, numeroTelefonico,
					numeroLicenciaConducir, vencimientoLicencia);
			return clienteDAO.actualizar(clienteActual, clienteActualizado);
		}
		return ResultadoOperacion.ok();
	}
	public ResultadoOperacion<Void> eliminar(String cedula) {
		return clienteDAO.eliminar(cedula);
	}
	
	public ResultadoOperacion<Cliente> obtener(String cedula) {
		Cliente cliente;
		if((cliente = clienteDAO.obtener(cedula)) == null) return ResultadoOperacion.error("No se encontro cliente con cedula especificada");
		return ResultadoOperacion.ok(cliente);
	}
	public List<Cliente> obtenerTodos() {
		return clienteDAO.obtenerTodos();
	}

	public ResultadoOperacion<Void> cedulaEsUnica(String cedula) {
		if(clienteDAO.obtener(cedula) != null) return ResultadoOperacion.error("Cedula ya existe");
		return ResultadoOperacion.ok();
	}
	
	public ResultadoOperacion<Void> licenciaDeConducirSigueVigente(LocalDate vencimientoLicencia){
		if(LocalDate.now().isAfter(vencimientoLicencia)) return ResultadoOperacion.error("La licencia de conducir debe estar vigente");
		return ResultadoOperacion.ok();
	}
	
}
