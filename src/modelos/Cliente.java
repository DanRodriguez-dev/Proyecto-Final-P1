package modelos;

import java.time.LocalDate;

public class Cliente {
	private final String cedula;
	private String nombres;
	private String apellidos;
	private String correo;
	private String numeroTelefonico;
	private String numeroLicenciaConducir;
	private LocalDate vencimientoLicencia;
	
	public Cliente(String cedula, String nombres, String apellidos, String correo,String numeroTelefonico,
			String numeroLicenciaConducir, LocalDate vencimientoLicencia) {
		this.cedula = cedula;
		this.nombres = nombres;
		this.apellidos = apellidos;
		this.correo = correo;
		this.numeroLicenciaConducir = numeroLicenciaConducir;
		this.vencimientoLicencia = vencimientoLicencia;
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

	public void setNumeroLicenciaConducir(String numeroLicenciaConducir) {
		this.numeroLicenciaConducir = numeroLicenciaConducir;
	}

	public LocalDate getVencimientoLicencia() {
		return vencimientoLicencia;
	}

	public void setVencimientoLicencia(LocalDate vencimientoLicencia) {
		this.vencimientoLicencia = vencimientoLicencia;
	}

	public String getCedula() {
		return cedula;
	}
	public String getNombreCompleto() {
		return getNombres() + " " + getApellidos();
	}
}
