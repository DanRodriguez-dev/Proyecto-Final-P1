package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import modelos.Cliente;
import modelos.DatosBaseVehiculo;
import modelos.EstadoVehiculoEnum;
import modelos.TipoVehiculoEnum;
import modelos.TransmisionVehiculoEnum;
import modelos.Vehiculo;
import util.ResultadoOperacion;

public class VehiculoDAO implements Creador<Vehiculo>,Lector<Vehiculo,String>,Modificador<Vehiculo>,Eliminador<String>,
Habilitador<String>{
	private final Connection conexion;
	private final LinkedHashMap<String,Vehiculo> hashVehiculos = new LinkedHashMap<>();
	
	public VehiculoDAO() throws SQLException{
		conexion = Conexion.getInstancia().getConexion();
		String query;
		for(TipoVehiculoEnum tipo : TipoVehiculoEnum.values()) {
			query = """
		SELECT v.matricula, v.marca, v.modelo, v.anio_lanzamiento, v.kilometraje, v.valoracion_mercado, v.estado, v.transmision
		,v.tipo, t.""" + tipo.getColumna() + " AS atributo FROM vehiculos AS v JOIN " +  tipo.getNombreTabla() +
		" AS t ON t.matricula = v.matricula ORDER BY v.matricula";
			try(PreparedStatement ps = conexion.prepareStatement(query);
				ResultSet rs = ps.executeQuery()){
				while(rs.next()) {
					Vehiculo vehiculo = tipo.crear(new DatosBaseVehiculo(rs.getString("matricula"),rs.getString("marca"),rs.getString("modelo"),rs.getInt("anio_lanzamiento"),
							rs.getDouble("kilometraje"),rs.getBigDecimal("valoracion_mercado"),EstadoVehiculoEnum.valueOf(rs.getString("estado")),
									TransmisionVehiculoEnum.valueOf(rs.getString("transmision")))
							, (Number)rs.getObject("atributo"));
					hashVehiculos.put(vehiculo.getMatricula(), vehiculo);
				}
			}
		}
	}
	
	@Override
	public ResultadoOperacion<Void> crear(Vehiculo vehiculo) {
		String query = """
				INSERT into vehiculos(matricula, marca, modelo, anio_lanzamiento, kilometraje, valoracion_mercado, estado, transmision, tipo)
				VALUES (?,?,?,?,?,?,?,?,?)
				""";
		String queryEspecifica = "INSERT into " + vehiculo.getTipoVehiculo().getNombreTabla() + "(matricula,tipo," +
				vehiculo.getTipoVehiculo().getColumna() + ") VALUES (?,?,?)";
		try (PreparedStatement ps = conexion.prepareStatement(query)){
				conexion.setAutoCommit(false);
				ps.setString(1, vehiculo.getMatricula());
				ps.setString(2, vehiculo.getMarca());
				ps.setString(3, vehiculo.getModelo());
				ps.setInt(4, vehiculo.getAnioLanzamiento());
				ps.setDouble(5, vehiculo.getKilometraje());
				ps.setBigDecimal(6, vehiculo.getValoracionDeMercado());
				ps.setString(7, vehiculo.getEstado().toString());
				ps.setString(8, vehiculo.getTipoTransmision().toString());
				ps.setString(9, vehiculo.getTipoVehiculo().toString());
				ps.executeUpdate();
				
				try(PreparedStatement psEspecifico = conexion.prepareStatement(queryEspecifica)){
					psEspecifico.setString(1, vehiculo.getMatricula());
					psEspecifico.setString(2, vehiculo.getTipoVehiculo().toString());
					psEspecifico.setObject(3, vehiculo.getAtributoEspecifico());
					psEspecifico.executeUpdate();
				}
				conexion.commit();
				hashVehiculos.put(vehiculo.getMatricula(),vehiculo);
				return ResultadoOperacion.ok();
		}

		catch(SQLException ex) {
			System.out.println(ex.getMessage());
			deshacerCommit();
			return ResultadoOperacion.error("Error al crear el vehiculo");
		} 
		finally {
			reestablecerAutoCommit();
		}
		
	}

	@Override
	public ResultadoOperacion<Void> eliminar(String matricula) {
		String query = "DELETE from vehiculos WHERE matricula = ?";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			ps.setString(1, matricula);
			if(ps.executeUpdate() == 0) return ResultadoOperacion.error("El vehiculo no existe");
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			return ResultadoOperacion.error("Error al eliminar el vehiculo");
		}
		hashVehiculos.remove(matricula);
		return ResultadoOperacion.ok();
	}

	@Override
	public ResultadoOperacion<Void> actualizar(Vehiculo vehiculoActual, Vehiculo vehiculoActualizado) {
		String query = "UPDATE vehiculos SET marca = ?, modelo = ?, anio_lanzamiento = ?, kilometraje = ?, valoracion_mercado = ?, estado = ?, transmision = ?" + 
				" WHERE matricula = ?";
		String queryEspecifico = "UPDATE " + vehiculoActualizado.getTipoVehiculo().getNombreTabla() + " SET " + vehiculoActualizado.getTipoVehiculo().getColumna() + " = ? WHERE matricula = ?";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			conexion.setAutoCommit(false);
			ps.setString(1, vehiculoActualizado.getMarca());
			ps.setString(2, vehiculoActualizado.getModelo());
			ps.setInt(3, vehiculoActualizado.getAnioLanzamiento());
			ps.setDouble(4, vehiculoActualizado.getKilometraje());
			ps.setBigDecimal(5, vehiculoActualizado.getValoracionDeMercado());
			ps.setString(6, vehiculoActualizado.getEstado().toString());
			ps.setString(7, vehiculoActualizado.getTipoTransmision().toString());
			ps.setString(8, vehiculoActualizado.getMatricula());
			if(ps.executeUpdate() == 0) {
				conexion.rollback();
				return ResultadoOperacion.error("El vehiculo no existe");
			}
			
			try(PreparedStatement psEspecifico = conexion.prepareStatement(queryEspecifico)){
				psEspecifico.setObject(1, vehiculoActualizado.getAtributoEspecifico());
				psEspecifico.setString(2, vehiculoActualizado.getMatricula());
				psEspecifico.executeUpdate();
			}
			conexion.commit();
			vehiculoActual.aplicarCambios(vehiculoActualizado);
			return ResultadoOperacion.ok();
			
		} catch (SQLException ex) {
			System.out.println(ex.getMessage());
			deshacerCommit();
			return ResultadoOperacion.error("Error al actualizar el vehiculo");
		}
		finally {
			reestablecerAutoCommit();
		}
	}
	
	/*Habilitar = sacar el vehiculo de FUERA_DE_SERVICIO (queda DISPONIBLE). Deshabilitar = ponerlo FUERA_DE_SERVICIO.
	 * Tambien se puede hacer con actualizar(); estas dos funciones son un atajo que solo cambia el estado*/
	@Override
	public ResultadoOperacion<Void> habilitar(String matricula) {
		Vehiculo vehiculo = hashVehiculos.get(matricula);
		if(vehiculo == null) return ResultadoOperacion.error("El vehiculo no existe");
		if(vehiculo.getEstado() != EstadoVehiculoEnum.FUERA_DE_SERVICIO) return ResultadoOperacion.error("El vehiculo no esta fuera de servicio");
		return cambiarEstado(vehiculo, EstadoVehiculoEnum.DISPONIBLE);
	}

	@Override
	public ResultadoOperacion<Void> deshabilitar(String matricula) {
		Vehiculo vehiculo = hashVehiculos.get(matricula);
		if(vehiculo == null) return ResultadoOperacion.error("El vehiculo no existe");
		if(vehiculo.getEstado() == EstadoVehiculoEnum.ALQUILADO) return ResultadoOperacion.error("No se puede deshabilitar un vehiculo alquilado");
		if(vehiculo.getEstado() == EstadoVehiculoEnum.FUERA_DE_SERVICIO) return ResultadoOperacion.error("El vehiculo ya esta fuera de servicio");
		return cambiarEstado(vehiculo, EstadoVehiculoEnum.FUERA_DE_SERVICIO);
	}

	private ResultadoOperacion<Void> cambiarEstado(Vehiculo vehiculo, EstadoVehiculoEnum nuevoEstado) {
		String query = "UPDATE vehiculos SET estado = ? WHERE matricula = ?";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			ps.setString(1, nuevoEstado.toString());
			ps.setString(2, vehiculo.getMatricula());
			if(ps.executeUpdate() == 0) return ResultadoOperacion.error("El vehiculo no existe");
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			return ResultadoOperacion.error("Error al cambiar el estado del vehiculo");
		}
		vehiculo.setEstado(nuevoEstado); // BD primero, memoria despues
		return ResultadoOperacion.ok();
	}

	@Override
	public Vehiculo obtener(String matricula) {
		Vehiculo vehiculo = hashVehiculos.get(matricula);
		return vehiculo;
	}

	@Override
	public List<Vehiculo> obtenerTodos() {
		// TODO Auto-generated method stub
		return Collections.unmodifiableList(new ArrayList<Vehiculo>(hashVehiculos.values()));
	}
	
	private void deshacerCommit() {
		try {
			if(conexion != null) {
				conexion.rollback();
			}
		}catch(SQLException ex) {
			
		}
	}
	
	private void reestablecerAutoCommit() {
		try {
			if(conexion != null) {
				conexion.setAutoCommit(true);
			}
		}catch(SQLException ex) {
			
		}
	}




}