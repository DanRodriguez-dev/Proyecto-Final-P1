package modelos;

import util.ResultadoOperacion;

public enum TipoVehiculoEnum {

AUTO {
	@Override
	public String getNombreAtributoAdicional() {
		return "Cantidad de puertas";
	}

	@Override
	public ResultadoOperacion<Void> evaluarAtributoEspecifico(Number atributo) {
		return Auto.evaluarCantidadPuertas(atributo);
	}

	@Override
	public Vehiculo crear(DatosBaseVehiculo d, Number atributo) {
		return new Auto(d,atributo);
	}

	@Override
	public String getNombreTabla() {
		return "autos";
	}

	@Override
	public String getColumna() {
		return "cantidad_puertas";
	}
},
MOTO {
	@Override
	public String getNombreAtributoAdicional() {
		return "Cilindrada";
	}

	@Override
	public ResultadoOperacion<Void> evaluarAtributoEspecifico(Number atributo) {
		return Moto.evaluarCilindrada(atributo);
	}

	@Override
	public Vehiculo crear(DatosBaseVehiculo d, Number atributo) {
		return new Moto(d,atributo);
	}

	@Override
	public String getNombreTabla() {
		return "motos";
	}

	@Override
	public String getColumna() {
		return "cilindrada";
	}
},
CAMIONETA {
	@Override
	public String getNombreAtributoAdicional() {
		return "Capacidad de carga";
	}

	@Override
	public ResultadoOperacion<Void> evaluarAtributoEspecifico(Number atributo) {
		return Camioneta.evaluarCapacidadCarga(atributo);
	}

	@Override
	public Vehiculo crear(DatosBaseVehiculo d, Number atributo) {
		return new Camioneta(d,atributo);
	}

	@Override
	public String getNombreTabla() {
		return "camionetas";
	}

	@Override
	public String getColumna() {
		return "capacidad_carga";
	}
};
	
public abstract String getNombreAtributoAdicional();
public abstract ResultadoOperacion<Void> evaluarAtributoEspecifico(Number atributo);
public abstract String getNombreTabla();
public abstract String getColumna();
public abstract Vehiculo crear(DatosBaseVehiculo d, Number atributo);
	
}
