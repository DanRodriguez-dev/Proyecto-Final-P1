package modelos;

import java.time.LocalDate;
import java.util.regex.Pattern;

import util.ResultadoOperacion;
import util.Validador;

public class Cliente {
	private final String cedula;
	private String nombres;
	private String apellidos;
	private String correo;
	private String numeroTelefonico;
	private final String numeroLicenciaConducir;
	private LocalDate vencimientoLicencia;
	private EstadoClienteEnum estadoCliente;
	
	public Cliente(String cedula, String nombres, String apellidos, String correo,String numeroTelefonico,
			String numeroLicenciaConducir, LocalDate vencimientoLicencia, EstadoClienteEnum estadoCliente) {
		this.cedula = cedula;
		this.nombres = nombres;
		this.apellidos = apellidos;
		this.correo = correo;
		this.numeroTelefonico = numeroTelefonico;
		this.numeroLicenciaConducir = numeroLicenciaConducir;
		this.vencimientoLicencia = vencimientoLicencia;
		this.estadoCliente = estadoCliente;
	}
	
	public String getNombres() {
		return nombres;
	}

	public void setNombres(String nombres) {
		this.nombres = nombres;
	}

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getNumeroTelefonico() {
		return numeroTelefonico;
	}

	public void setNumeroTelefonico(String numeroTelefonico) {
		this.numeroTelefonico = numeroTelefonico;
	}

	public String getNumeroLicenciaConducir() {
		return numeroLicenciaConducir;
	}

	public LocalDate getVencimientoLicencia() {
		return vencimientoLicencia;
	}

	public void setVencimientoLicencia(LocalDate vencimientoLicencia) {
		this.vencimientoLicencia = vencimientoLicencia;
	}
	public EstadoClienteEnum getEstadoCliente() {
		return estadoCliente;
	}
	public void setEstadoCliente(EstadoClienteEnum estadoCliente) {
		this.estadoCliente = estadoCliente;
	}

	public String getCedula() {
		return cedula;
	}
	public String getNombreCompleto() {
		return getNombres() + " " + getApellidos();
	}
	
	//Nota: No hay que validar nuevamente si la licencia de conducir es solo numerica o si tiene la cantidad de caracteres indicados ya que todo eso esta cubierto si son identicas
	public static ResultadoOperacion<Void> evaluarDatosBase(String cedula, String nombres, String apellidos, String correo,String numeroTelefonico,
			String numeroLicenciaConducir, LocalDate vencimientoLicencia){
		ResultadoOperacion<Void> res;
		if(!(res = Validador.longitudTextoEsValida(cedula, 11, "La cedula es obligatoria y debe tener 11 caracteres"))
				.fueOperacionExitosa()) return res;
		if(!(res = Validador.textoEsSoloNumerico(cedula, "La cedula solo debe contener numeros"))
				.fueOperacionExitosa()) return res;
		if(!(res = Validador.longitudTextoEsValida(nombres, 2, 60, "El nombre\s es obligatorio y debe estar entre 2 y 60 caracteres"))
				.fueOperacionExitosa()) return res;
		if(!(res = Validador.longitudTextoEsValida(apellidos, 2, 100, "Los apellidos son obligatorios y deben estar entre 2 y 100 caracteres"))
				.fueOperacionExitosa()) return res;
		
		if(!(res = correoEsValido(correo)).fueOperacionExitosa()) return res;
		
		if(!(res = Validador.longitudTextoEsValida(numeroTelefonico, 10, "El numero telefonico es obligatorio y debe ser igual a 10 caracteres"))
				.fueOperacionExitosa()) return res;
		if(!(res = Validador.textoEsSoloNumerico(numeroTelefonico, "El numero telefonico solo debe contener numeros"))
				.fueOperacionExitosa()) return res;
		
		if(!numeroLicenciaConducir.equals(cedula)) return ResultadoOperacion.error("La licencia de conducir y la cedula deben ser identicas");
		if(vencimientoLicencia == null) return ResultadoOperacion.error("La fecha de vencimiento de la licencia es obligatoria");
		
		return ResultadoOperacion.ok();
	}
	
	public static ResultadoOperacion<Void> correoEsValido(String correo){
		String patronRegex =  "^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@" 
		        + "[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$";
		if(correo == null || correo.length() == 0) return ResultadoOperacion.error("El correo es obligatorio");
		if(!Pattern.matches(patronRegex,correo)) return ResultadoOperacion.error("Correo electronico invalido");
		
		return ResultadoOperacion.ok();
		
	}
	
	public void aplicarCambios(Cliente clienteActualizado) {
		this.nombres = clienteActualizado.getNombres();
		this.apellidos = clienteActualizado.getApellidos();
		this.correo = clienteActualizado.getCorreo();
		this.numeroTelefonico = clienteActualizado.getNumeroTelefonico();
		this.vencimientoLicencia = clienteActualizado.getVencimientoLicencia();
	}

}
