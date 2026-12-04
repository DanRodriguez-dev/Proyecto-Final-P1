package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import modelos.Alquiler;
import modelos.AlquilerDatosAplicados;
import modelos.EstadoAlquilerEnum;
import modelos.EstadoVehiculoEnum;
import util.ResultadoOperacion;

public class AlquilerDAO implements Creador<Alquiler>,Lector<Alquiler,Integer>, Eliminador<Integer>{
	private final Connection conexion;
	private final ClienteDAO clienteDAO;
	private final VehiculoDAO vehiculoDAO;
	private LinkedHashMap<Integer,Alquiler> hashAlquiler = new LinkedHashMap<>();
	
	public AlquilerDAO(ClienteDAO clienteDAO, VehiculoDAO vehiculoDAO) throws SQLException{
		conexion = Conexion.getInstancia().getConexion();
		this.clienteDAO = clienteDAO;
		this.vehiculoDAO = vehiculoDAO;
		
		String query = """
				SELECT id_alquiler,cedula_cliente,matricula_vehiculo,fecha_inicio,fecha_devolucion_prevista,fecha_devolucion,
				estado,valoracion_aplicada,tarifa_diaria_aplicada,seguro_diario_aplicado,porcentaje_itbis_aplicado,porcentaje_descuento_aplicado,
				factor_penalidad_aplicado,monto_penalidad,total FROM alquileres
				""";
		try(PreparedStatement ps = conexion.prepareStatement(query);
			ResultSet rs = ps.executeQuery()){
			AlquilerDatosAplicados d;
			while(rs.next()) {
				d = new AlquilerDatosAplicados(
						rs.getBigDecimal("valoracion_aplicada"),
						rs.getBigDecimal("tarifa_diaria_aplicada"),
						rs.getBigDecimal("seguro_diario_aplicado"),
						rs.getBigDecimal("porcentaje_itbis_aplicado"),
						rs.getBigDecimal("porcentaje_descuento_aplicado"),
						rs.getBigDecimal("factor_penalidad_aplicado")
						);
			Alquiler alquiler = new Alquiler(
					rs.getInt("id_alquiler"),
					this.clienteDAO.obtener(rs.getString("cedula_cliente")),
					this.vehiculoDAO.obtener(rs.getString("matricula_vehiculo")),
					rs.getObject("fecha_inicio",LocalDate.class),
					rs.getObject("fecha_devolucion_prevista",LocalDate.class),
					rs.getObject("fecha_devolucion",LocalDate.class),
					EstadoAlquilerEnum.valueOf(rs.getString("estado")),
					d
					);	
			hashAlquiler.put(alquiler.getIdAlquiler(), alquiler);
			}
		}
	}
	@Override
	public ResultadoOperacion<Void> crear(Alquiler alquiler) {
		String query = """
				INSERT INTO alquileres (cedula_cliente,matricula_vehiculo,fecha_inicio,fecha_devolucion_prevista,fecha_devolucion,
				estado,valoracion_aplicada,tarifa_diaria_aplicada,seguro_diario_aplicado,porcentaje_itbis_aplicado,porcentaje_descuento_aplicado,
				factor_penalidad_aplicado,monto_penalidad,total) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)
				""";
		String queryVehiculo = "UPDATE vehiculos SET estado = ? WHERE matricula = ?";
		int idAlquiler;
		try(PreparedStatement ps = conexion.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)){
			conexion.setAutoCommit(false);
			ps.setString(1, alquiler.getCliente().getCedula());
			ps.setString(2, alquiler.getVehiculo().getMatricula());
			ps.setDate(3, Date.valueOf(alquiler.getFechaInicioAlquiler()));
			ps.setDate(4, Date.valueOf(alquiler.getFechaDevolucionPrevista()));
			if(alquiler.getFechaDevolucion() == null) ps.setNull(5, Types.DATE); // un alquiler nuevo aun no tiene devolucion
			else ps.setDate(5, Date.valueOf(alquiler.getFechaDevolucion()));
			ps.setString(6, alquiler.getEstadoAlquiler().toString());
			ps.setBigDecimal(7, alquiler.getValoracionDeMercadoAplicado());
			ps.setBigDecimal(8, alquiler.getTarifaDiariaAplicada());
			ps.setBigDecimal(9, alquiler.getSeguroDiarioAplicado());
			ps.setBigDecimal(10, alquiler.getPorcentajeITBISAplicado());
			ps.setBigDecimal(11, alquiler.getPorcentajeDescuentoAplicado());
			ps.setBigDecimal(12, alquiler.getFactorPenalidadAplicado());
			ps.setBigDecimal(13, alquiler.getMontoPenalidad());
			ps.setBigDecimal(14, alquiler.getTotal());
			ps.executeUpdate();
			
			try(ResultSet rs = ps.getGeneratedKeys()){
				if(!rs.next()) throw new SQLException("La base de datos no devuelvo los IDs generados");
				idAlquiler = rs.getInt(1);
			}
			try(PreparedStatement psVehiculo = conexion.prepareStatement(queryVehiculo)){
				psVehiculo.setString(1, EstadoVehiculoEnum.ALQUILADO.toString());
				psVehiculo.setString(2, alquiler.getVehiculo().getMatricula());
				psVehiculo.executeUpdate();
			}
			conexion.commit();
			alquiler.setIdAlquiler(idAlquiler);
			hashAlquiler.put(alquiler.getIdAlquiler(), alquiler);
			alquiler.getVehiculo().setEstado(EstadoVehiculoEnum.ALQUILADO);
			return ResultadoOperacion.ok();
			
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			deshacerCommit();
			return ResultadoOperacion.error("Error al crear el alquiler");
		}
		finally {
			reestablecerAutoCommit();
		}
	}

	@Override
	public Alquiler obtener(Integer idAlquiler) {
		return hashAlquiler.get(idAlquiler);
	}

	@Override
	public List<Alquiler> obtenerTodos() {
		return Collections.unmodifiableList(new ArrayList<Alquiler>(hashAlquiler.values()));
	}

	/*Cierra un alquiler ACTIVO: guarda fecha de devolucion, penalidad y total, y deja el vehiculo DISPONIBLE (una transaccion).
	 * Los montos se calculan con obtenerDesglose(fecha) ANTES de tocar el objeto: si la BD falla, el Alquiler no cambia*/
	public ResultadoOperacion<Void> finalizar(Alquiler alquiler, LocalDate fechaDevolucion) {
		if(alquiler == null || hashAlquiler.get(alquiler.getIdAlquiler()) != alquiler) return ResultadoOperacion.error("El alquiler no existe");
		if(alquiler.getEstadoAlquiler() != EstadoAlquilerEnum.ACTIVO) return ResultadoOperacion.error("El alquiler ya fue finalizado");
		LinkedHashMap<String,BigDecimal> desglose = alquiler.obtenerDesglose(fechaDevolucion);
		String query = "UPDATE alquileres SET fecha_devolucion = ?, estado = ?, monto_penalidad = ?, total = ? "
				+ "WHERE id_alquiler = ? AND estado = ?";
		String queryVehiculo = "UPDATE vehiculos SET estado = ? WHERE matricula = ? AND estado = ?";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			conexion.setAutoCommit(false);
			ps.setDate(1, Date.valueOf(fechaDevolucion));
			ps.setString(2, EstadoAlquilerEnum.FINALIZADO.toString());
			ps.setBigDecimal(3, desglose.get("Cargo por retraso"));
			ps.setBigDecimal(4, desglose.get("Total"));
			ps.setInt(5, alquiler.getIdAlquiler());
			ps.setString(6, EstadoAlquilerEnum.ACTIVO.toString());
			if(ps.executeUpdate() == 0) {
				conexion.rollback();
				return ResultadoOperacion.error("El alquiler no existe o ya fue finalizado");
			}
			try(PreparedStatement psVehiculo = conexion.prepareStatement(queryVehiculo)){
				psVehiculo.setString(1, EstadoVehiculoEnum.DISPONIBLE.toString());
				psVehiculo.setString(2, alquiler.getVehiculo().getMatricula());
				psVehiculo.setString(3, EstadoVehiculoEnum.ALQUILADO.toString());
				psVehiculo.executeUpdate();
			}
			conexion.commit();
			alquiler.finalizarAlquiler(fechaDevolucion);
			if(alquiler.getVehiculo().getEstado() == EstadoVehiculoEnum.ALQUILADO) alquiler.getVehiculo().setEstado(EstadoVehiculoEnum.DISPONIBLE);
			return ResultadoOperacion.ok();
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			deshacerCommit();
			return ResultadoOperacion.error("Error al finalizar el alquiler");
		}
		finally {
			reestablecerAutoCommit();
		}
	}

	/*Elimina el alquiler por completo. El vehiculo solo se libera si el alquiler estaba ACTIVO (y el vehiculo seguia ALQUILADO):
	 * borrar un alquiler viejo no debe liberar un vehiculo que tiene otro alquiler en curso*/
	@Override
	public ResultadoOperacion<Void> eliminar(Integer idAlquiler) {
		Alquiler alquiler = obtener(idAlquiler);
		if(alquiler == null) return ResultadoOperacion.error("El alquiler no existe");
		boolean estabaActivo = alquiler.getEstadoAlquiler() == EstadoAlquilerEnum.ACTIVO;
		String query = "DELETE from alquileres where id_alquiler = ?";
		String queryVehiculos = "UPDATE vehiculos SET estado = ? WHERE matricula = ? AND estado = ?";
		try(PreparedStatement ps = conexion.prepareStatement(query)){
			conexion.setAutoCommit(false);
			ps.setInt(1,idAlquiler);
			if(ps.executeUpdate() == 0) {
				conexion.rollback();
				return ResultadoOperacion.error("El alquiler ya no existe en la base de datos");
			}
			if(estabaActivo) {
				try(PreparedStatement psVehiculo = conexion.prepareStatement(queryVehiculos)){
					psVehiculo.setString(1, EstadoVehiculoEnum.DISPONIBLE.toString());
					psVehiculo.setString(2, alquiler.getVehiculo().getMatricula());
					psVehiculo.setString(3, EstadoVehiculoEnum.ALQUILADO.toString());
					psVehiculo.executeUpdate();
				}
			}
			conexion.commit();
			hashAlquiler.remove(idAlquiler);
			if(estabaActivo && alquiler.getVehiculo().getEstado() == EstadoVehiculoEnum.ALQUILADO) {
				alquiler.getVehiculo().setEstado(EstadoVehiculoEnum.DISPONIBLE);
			}
			return ResultadoOperacion.ok();
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			deshacerCommit();
			return ResultadoOperacion.error("Error al eliminar el alquiler");
		}
		finally {
			reestablecerAutoCommit();
		}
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