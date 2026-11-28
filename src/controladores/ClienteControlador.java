package controladores;

import java.time.LocalDate;
import java.util.List;

import dao.ClienteDAO;
import modelos.Cliente;
import util.ResultadoOperacion;

public class ClienteControlador {
	ClienteDAO clienteDAO = new ClienteDAO();
	public ResultadoOperacion<Void> crear(String cedula, String nombres, String correo, String numeroTelefonico, String numeroLicenciaConducir,
			LocalDate vencimientoLicencia) {
		return null;
	}
	public ResultadoOperacion<Void> actualizar(String cedula, String nombres, String correo, String numeroTelefonico, String numeroLicenciaConducir,
			LocalDate vencimientoLicencia) {
		return null;
	}
	public ResultadoOperacion<Void> eliminar(String matricula) {
		return null;
	}
	public ResultadoOperacion<Cliente> obtener(String matricula) {
		return null;
	}
	public List<Cliente> obtenerTodos() {
		return null;
	}
	//--------//
	public ResultadoOperacion<Void> tieneCedulaLongitudAdecuada(String cedula) {
		if(cedula == null || cedula.isBlank() || cedula.length() != 11) return ResultadoOperacion.error("Cedula debe ser igual a 11 caracteres");
		return ResultadoOperacion.ok();
	}
	public ResultadoOperacion<Void> cedulaEsUnica(String matricula) {
		//Aqui falta el codigo
		return null;
	}
	
}
