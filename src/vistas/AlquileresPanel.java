package vistas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;

import controladores.AlquilerControlador;
import controladores.ClienteControlador;
import controladores.VehiculoControlador;
import modelos.Alquiler;
import modelos.Cliente;
import modelos.EstadoAlquilerEnum;
import modelos.EstadoClienteEnum;
import modelos.EstadoVehiculoEnum;
import modelos.Vehiculo;
import util.ResultadoOperacion;

class AlquileresPanel extends PanelBase {
	private static final long serialVersionUID = 1L;

	private final AlquilerControlador alquilerControlador;
	private final ClienteControlador clienteControlador;
	private final VehiculoControlador vehiculoControlador;

	private List<Alquiler> alquileres = new ArrayList<Alquiler>();
	private final List<Alquiler> activos = new ArrayList<Alquiler>();
	private final List<Alquiler> historial = new ArrayList<Alquiler>();
	private final List<Cliente> clientesActivos = new ArrayList<Cliente>();
	private final List<Vehiculo> vehiculosDisponibles = new ArrayList<Vehiculo>();

	private final JComboBox<String> cmbCliente = new JComboBox<String>();
	private final JComboBox<String> cmbVehiculo = new JComboBox<String>();
	private final CampoFecha txtInicio = new CampoFecha();
	private final CampoFecha txtPrevista = new CampoFecha();
	private final JButton btnCalcular = boton("Calcular desglose");
	private final JButton btnRegistrar = botonPrimario("Registrar alquiler");
	private final JTextArea areaDesglose = new JTextArea(9, 28);

	private final JTable tablaActivos = crearTabla("ID", "Cliente", "Vehículo", "Inicio", "Devolución prevista", "Estado");
	private final JButton btnDevolver = botonPrimario("Registrar devolución");

	private final JTable tablaHistorial = crearTabla("ID", "Cliente", "Vehículo", "Inicio", "Devolución prevista", "Devuelto", "Total", "Estado");
	private final JComboBox<String> cmbEstado = combo("Estado: todos", "Estado: Activo", "Estado: Finalizado");
	private final JButton btnEliminar = botonPeligro("Eliminar");
	private final JTextArea areaDetalle = new JTextArea(3, 40);

	AlquileresPanel(AlquilerControlador alquilerControlador, ClienteControlador clienteControlador, VehiculoControlador vehiculoControlador) {
		super("Alquileres");
		this.alquilerControlador = alquilerControlador;
		this.clienteControlador = clienteControlador;
		this.vehiculoControlador = vehiculoControlador;

		JTabbedPane pestanas = new JTabbedPane();
		pestanas.addTab("Nuevo alquiler", crearPestanaNuevo());
		pestanas.addTab("Devoluciones", crearPestanaDevoluciones());
		pestanas.addTab("Historial", crearPestanaHistorial());
		add(pestanas, BorderLayout.CENTER);

		columnaEstado(tablaActivos, 5);
		columnaEstado(tablaHistorial, 7);
		anchos(tablaActivos, 40, 160, 220, 100, 140, 100);
		anchos(tablaHistorial, 40, 140, 200, 90, 130, 90, 120, 100);
		recargar();
	}

	private JPanel crearPestanaNuevo() {
		JPanel formulario = new JPanel(new GridBagLayout());
		agregarCampo(formulario, 0, "Cliente", cmbCliente);
		agregarCampo(formulario, 1, "Vehículo", cmbVehiculo);
		agregarCampo(formulario, 2, "Fecha de inicio", txtInicio);
		agregarCampo(formulario, 3, "Devolución prevista", txtPrevista);
		txtInicio.setFecha(LocalDate.now());

		areaDesglose.setEditable(false);
		areaDesglose.setBorder(BorderFactory.createTitledBorder("Desglose estimado"));

		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		botones.add(btnCalcular);
		botones.add(btnRegistrar);

		JPanel izquierda = new JPanel(new BorderLayout(0, 10));
		izquierda.add(formulario, BorderLayout.NORTH);
		izquierda.add(botones, BorderLayout.CENTER);

		JPanel pestana = new JPanel(new BorderLayout(20, 0));
		pestana.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
		pestana.add(izquierda, BorderLayout.WEST);
		pestana.add(areaDesglose, BorderLayout.CENTER);
		return pestana;
	}

	private JPanel crearPestanaDevoluciones() {
		JPanel pestana = new JPanel(new BorderLayout(0, 10));
		pestana.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
		pestana.add(crearBarra(btnDevolver), BorderLayout.NORTH);
		pestana.add(new JScrollPane(tablaActivos), BorderLayout.CENTER);
		return pestana;
	}

	private JPanel crearPestanaHistorial() {
		areaDetalle.setEditable(false);
		areaDetalle.setLineWrap(true);
		areaDetalle.setWrapStyleWord(true);
		areaDetalle.setBorder(BorderFactory.createTitledBorder("Desglose del alquiler seleccionado"));

		JPanel pestana = new JPanel(new BorderLayout(0, 10));
		pestana.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
		pestana.add(crearBarra(cmbEstado, btnEliminar), BorderLayout.NORTH);
		pestana.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
		pestana.add(areaDetalle, BorderLayout.SOUTH);
		return pestana;
	}

	@Override
	void recargar() {
		alquileres = obtenerAlquileres();
		List<Cliente> clientes = obtenerClientes();
		List<Vehiculo> vehiculos = obtenerVehiculos();

		clientesActivos.clear();
		List<String> textosClientes = new ArrayList<String>();
		for (Cliente c : clientes) {
			if (c.getEstadoCliente() == EstadoClienteEnum.ACTIVO) {
				clientesActivos.add(c);
				textosClientes.add(c.getCedula() + " · " + c.getNombreCompleto());
			}
		}
		vehiculosDisponibles.clear();
		List<String> textosVehiculos = new ArrayList<String>();
		for (Vehiculo v : vehiculos) {
			if (v.getEstado() == EstadoVehiculoEnum.DISPONIBLE) {
				vehiculosDisponibles.add(v);
				textosVehiculos.add(v.getMatricula() + " · " + v.getMarca() + " " + v.getModelo());
			}
		}
		cmbCliente.setModel(new DefaultComboBoxModel<String>(textosClientes.toArray(new String[0])));
		cmbVehiculo.setModel(new DefaultComboBoxModel<String>(textosVehiculos.toArray(new String[0])));

		aplicarFiltros();
	}

	@Override
	void aplicarFiltros() {
		int estado = cmbEstado.getSelectedIndex() - 1;

		vaciar(tablaActivos);
		activos.clear();
		vaciar(tablaHistorial);
		historial.clear();
		for (Alquiler a : alquileres) {
			if (a.getEstadoAlquiler() == EstadoAlquilerEnum.ACTIVO) {
				activos.add(a);
				agregarFila(tablaActivos, a.getIdAlquiler(), a.getCliente().getNombreCompleto(), textoVehiculo(a),
						a.getFechaInicioAlquiler().format(FECHA), a.getFechaDevolucionPrevista().format(FECHA), a.getEstadoAlquiler());
			}
			if (estado >= 0 && a.getEstadoAlquiler() != EstadoAlquilerEnum.values()[estado]) {
				continue;
			}
			historial.add(a);

			String devuelto = a.getFechaDevolucion() == null ? "—" : a.getFechaDevolucion().format(FECHA);
			agregarFila(tablaHistorial, a.getIdAlquiler(), a.getCliente().getNombreCompleto(), textoVehiculo(a),
					a.getFechaInicioAlquiler().format(FECHA), a.getFechaDevolucionPrevista().format(FECHA), devuelto,
					dinero(a.getTotal()), a.getEstadoAlquiler());
		}
		seleccionCambio();
	}

	private static String textoVehiculo(Alquiler a) {
		return a.getVehiculo().getMatricula() + " · " + a.getVehiculo().getMarca() + " " + a.getVehiculo().getModelo();
	}

	private Alquiler activoSeleccionado() {
		int fila = tablaActivos.getSelectedRow();
		return fila < 0 ? null : activos.get(fila);
	}

	private Alquiler historialSeleccionado() {
		int fila = tablaHistorial.getSelectedRow();
		return fila < 0 ? null : historial.get(fila);
	}

	@Override
	void seleccionCambio() {
		btnDevolver.setEnabled(activoSeleccionado() != null);

		Alquiler a = historialSeleccionado();
		btnEliminar.setEnabled(a != null);

		areaDetalle.setText(a == null ? "Seleccione un alquiler para ver su desglose." : textoDesglose(a.obtenerDesglose(), "   ·   "));
	}

	@Override
	String resumen() {
		int cantidadActivos = 0;
		for (Alquiler a : alquileres) {
			if (a.getEstadoAlquiler() == EstadoAlquilerEnum.ACTIVO) {
				cantidadActivos++;
			}
		}
		return alquileres.size() + " alquileres   ·   " + cantidadActivos + " activos   ·   " + (alquileres.size() - cantidadActivos) + " finalizados";
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origen = e.getSource();
		if (origen == btnCalcular) {
			calcularDesglose();
		} else if (origen == btnRegistrar) {
			registrarAlquiler();
		} else if (origen == btnDevolver) {
			registrarDevolucion();
		} else if (origen == btnEliminar) {
			eliminarSeleccionado();
		} else {
			aplicarFiltros();
		}
	}

	private Cliente clienteElegido() {
		int i = cmbCliente.getSelectedIndex();
		return i < 0 ? null : clientesActivos.get(i);
	}

	private Vehiculo vehiculoElegido() {
		int i = cmbVehiculo.getSelectedIndex();
		return i < 0 ? null : vehiculosDisponibles.get(i);
	}

	private void calcularDesglose() {
		Cliente cliente = clienteElegido();
		Vehiculo vehiculo = vehiculoElegido();
		LocalDate inicio = txtInicio.getFecha();
		LocalDate prevista = txtPrevista.getFecha();
		if (cliente == null || vehiculo == null) {
			mostrarError(this, "Debe haber un cliente activo y un vehículo disponible.");
		} else if (inicio == null || prevista == null) {
			mostrarError(this, "Las fechas deben ser válidas (dd/MM/aaaa).");
		} else {
			Alquiler temporal = new Alquiler(cliente, vehiculo, inicio, prevista);
			areaDesglose.setText(textoDesglose(temporal.obtenerDesglose(), "\n"));
		}
	}

	private void registrarAlquiler() {
		Cliente cliente = clienteElegido();
		Vehiculo vehiculo = vehiculoElegido();
		LocalDate inicio = txtInicio.getFecha();
		LocalDate prevista = txtPrevista.getFecha();
		if (inicio == null || prevista == null) {
			mostrarError(this, "Las fechas deben ser válidas (dd/MM/aaaa).");
			return;
		}

		if (mostrarResultado(this, crearAlquiler(cliente, vehiculo, inicio, prevista))) {
			areaDesglose.setText("");
			txtPrevista.setFecha(null);
			recargar();
		}
	}

	private void registrarDevolucion() {
		Alquiler alquiler = activoSeleccionado();
		CampoFecha txtDevolucion = new CampoFecha();
		txtDevolucion.setFecha(LocalDate.now());
		Object[] contenido = { "Cliente: " + alquiler.getCliente().getNombreCompleto(), "Vehículo: " + textoVehiculo(alquiler),
				"Fecha de devolución real:", txtDevolucion };
		int respuesta = JOptionPane.showConfirmDialog(this, contenido, "Registrar devolución", JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);
		if (respuesta != JOptionPane.OK_OPTION) {
			return;
		}
		LocalDate fecha = txtDevolucion.getFecha();
		if (fecha == null) {
			mostrarError(this, "La fecha de devolución debe ser válida (dd/MM/aaaa).");
		} else if (mostrarResultado(this, finalizarAlquiler(alquiler.getIdAlquiler(), fecha))) {
			recargar();
		}
	}

	private void eliminarSeleccionado() {
		Alquiler a = historialSeleccionado();
		int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar el alquiler #" + a.getIdAlquiler() + "?\nEsta acción no se puede deshacer.",
				"Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (respuesta == JOptionPane.YES_OPTION && mostrarResultado(this, eliminarAlquiler(a.getIdAlquiler()))) {
			recargar();
		}
	}

	private List<Alquiler> obtenerAlquileres() {
		return alquilerControlador.obtenerTodos();
	}

	private List<Cliente> obtenerClientes() {
		return clienteControlador.obtenerTodos();
	}

	private List<Vehiculo> obtenerVehiculos() {
		return vehiculoControlador.obtenerTodos();
	}

	private ResultadoOperacion<Void> crearAlquiler(Cliente cliente, Vehiculo vehiculo, LocalDate inicio, LocalDate prevista) {
		return alquilerControlador.crear(cliente, vehiculo, inicio, prevista);
	}

	private ResultadoOperacion<Void> finalizarAlquiler(int idAlquiler, LocalDate fechaDevolucionReal) {
		return alquilerControlador.finalizar(idAlquiler, fechaDevolucionReal);
	}

	private ResultadoOperacion<Void> eliminarAlquiler(int idAlquiler) {
		return alquilerControlador.eliminar(idAlquiler);
	}
}
