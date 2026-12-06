package vistas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import controladores.VehiculoControlador;
import modelos.EstadoVehiculoEnum;
import modelos.TipoVehiculoEnum;
import modelos.TransmisionVehiculoEnum;
import modelos.Vehiculo;
import util.ResultadoOperacion;

class VehiculosPanel extends PanelBase {
	private static final long serialVersionUID = 1L;
	private static final int COLUMNA_ESTADO = 9;

	private final VehiculoControlador vehiculoControlador;

	private List<Vehiculo> vehiculos = new ArrayList<Vehiculo>();
	private final List<Vehiculo> visibles = new ArrayList<Vehiculo>();

	private final JTextField txtBuscar = campoBusqueda("Buscar vehículo…");
	private final JComboBox<String> cmbTipo = combo(opciones("Tipo", TipoVehiculoEnum.values()));
	private final JComboBox<String> cmbEstado = combo(opciones("Estado", EstadoVehiculoEnum.values()));
	private final JCheckBox chkInactivos = casilla("Ver fuera de servicio");
	private final JButton btnNuevo = botonPrimario("Nuevo vehículo");
	private final JButton btnEditar = boton("Editar");
	private final JButton btnEliminar = botonPeligro("Eliminar");

	private final JTable tabla = crearTabla("Matrícula", "Tipo", "Marca", "Modelo", "Año", "Kilometraje", "Transmisión",
			"Valoración", "Atributo", "Estado");

	VehiculosPanel(VehiculoControlador vehiculoControlador) {
		super("Vehículos");
		this.vehiculoControlador = vehiculoControlador;

		cabecera.add(crearBarra(txtBuscar, cmbTipo, cmbEstado, chkInactivos, btnNuevo, btnEditar, btnEliminar));
		columnaEstado(tabla, COLUMNA_ESTADO);
		anchos(tabla, 90, 80, 90, 90, 50, 110, 100, 150, 190, 110);
		add(new JScrollPane(tabla), BorderLayout.CENTER);

		recargar();
	}

	private static String[] opciones(String prefijo, Object[] valores) {
		String[] nombres = nombres(valores);
		String[] opciones = new String[nombres.length + 1];
		opciones[0] = prefijo + ": todos";
		for (int i = 0; i < nombres.length; i++) {
			opciones[i + 1] = prefijo + ": " + nombres[i];
		}
		return opciones;
	}

	@Override
	void recargar() {
		vehiculos = obtenerVehiculos();
		aplicarFiltros();
	}

	@Override
	void aplicarFiltros() {
		String texto = txtBuscar.getText().trim();
		int tipo = cmbTipo.getSelectedIndex() - 1;
		int estado = cmbEstado.getSelectedIndex() - 1;

		vaciar(tabla);
		visibles.clear();
		for (Vehiculo v : vehiculos) {
			if (!contiene(texto, v.getMatricula(), v.getMarca(), v.getModelo())) {
				continue;
			}
			if (tipo >= 0 && v.getTipoVehiculo() != TipoVehiculoEnum.values()[tipo]) {
				continue;
			}
			if (estado >= 0 && v.getEstado() != EstadoVehiculoEnum.values()[estado]) {
				continue;
			}
			boolean fueraDeServicio = v.getEstado() == EstadoVehiculoEnum.FUERA_DE_SERVICIO;
			boolean pedidoEnFiltro = estado >= 0 && EstadoVehiculoEnum.values()[estado] == EstadoVehiculoEnum.FUERA_DE_SERVICIO;
			if (fueraDeServicio && !chkInactivos.isSelected() && !pedidoEnFiltro) {
				continue;
			}
			visibles.add(v);
			agregarFila(tabla, v.getMatricula(), amigable(v.getTipoVehiculo()), v.getMarca(), v.getModelo(), v.getAnioLanzamiento(),
					String.format(Locale.US, "%,.1f km", v.getKilometraje()), amigable(v.getTipoTransmision()),
					dinero(v.getValoracionDeMercado()),
					v.getTipoVehiculo().getNombreAtributoAdicional() + ": " + v.getAtributoEspecifico(), v.getEstado());
		}
		seleccionCambio();
	}

	private Vehiculo vehiculoSeleccionado() {
		int fila = tabla.getSelectedRow();
		return fila < 0 ? null : visibles.get(fila);
	}

	@Override
	void seleccionCambio() {
		boolean haySeleccion = vehiculoSeleccionado() != null;
		btnEditar.setEnabled(haySeleccion);
		btnEliminar.setEnabled(haySeleccion);
	}

	@Override
	String resumen() {
		int disponibles = 0, alquilados = 0, fueraDeServicio = 0;
		for (Vehiculo v : vehiculos) {
			if (v.getEstado() == EstadoVehiculoEnum.DISPONIBLE) {
				disponibles++;
			} else if (v.getEstado() == EstadoVehiculoEnum.ALQUILADO) {
				alquilados++;
			} else if (v.getEstado() == EstadoVehiculoEnum.FUERA_DE_SERVICIO) {
				fueraDeServicio++;
			}
		}
		return vehiculos.size() + " vehículos   ·   " + disponibles + " disponibles   ·   " + alquilados + " alquilados   ·   "
				+ fueraDeServicio + " fuera de servicio";
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origen = e.getSource();
		if (origen == btnNuevo) {
			new VehiculoDialog(this, null).setVisible(true);
		} else if (origen == btnEditar) {
			new VehiculoDialog(this, vehiculoSeleccionado()).setVisible(true);
		} else if (origen == btnEliminar) {
			eliminarSeleccionado();
		} else {
			aplicarFiltros();
	}
	}

	private void eliminarSeleccionado() {
		Vehiculo v = vehiculoSeleccionado();
		int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar el vehículo " + v.getMatricula() + "?\nEsta acción no se puede deshacer.",
				"Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (respuesta == JOptionPane.YES_OPTION && mostrarResultado(this, eliminarVehiculo(v.getMatricula()))) {
			recargar();
		}
	}

	private List<Vehiculo> obtenerVehiculos() {
		return vehiculoControlador.obtenerTodos();
	}

	ResultadoOperacion<Void> crearVehiculo(String matricula, String marca, String modelo, int anio, double kilometraje,
			BigDecimal valoracion, TransmisionVehiculoEnum transmision, TipoVehiculoEnum tipo, Number atributo) {
		return vehiculoControlador.crear(matricula, marca, modelo, anio, kilometraje, valoracion, transmision, tipo, atributo);
	}

	ResultadoOperacion<Void> actualizarVehiculo(String matricula, String marca, String modelo, int anio, double kilometraje,
			BigDecimal valoracion, EstadoVehiculoEnum estado, TransmisionVehiculoEnum transmision, TipoVehiculoEnum tipo, Number atributo) {
		return vehiculoControlador.actualizar(matricula, marca, modelo, anio, kilometraje, valoracion, estado, transmision,
				tipo, atributo);
	}

	private ResultadoOperacion<Void> eliminarVehiculo(String matricula) {
		return vehiculoControlador.eliminar(matricula);
	}

	private static class VehiculoDialog extends JDialog implements ActionListener {
		private static final long serialVersionUID = 1L;

		private final VehiculosPanel panel;
		private final Vehiculo vehiculo;

		private final JTextField txtMatricula = new JTextField(18);
		private final JComboBox<String> cmbTipo = new JComboBox<String>(nombres(TipoVehiculoEnum.values()));
		private final JTextField txtMarca = new JTextField();
		private final JTextField txtModelo = new JTextField();
		private final JTextField txtAnio = new JTextField();
		private final JTextField txtKilometraje = new JTextField();
		private final JComboBox<String> cmbTransmision = new JComboBox<String>(nombres(TransmisionVehiculoEnum.values()));
		private final JTextField txtValoracion = new JTextField();
		private final JTextField txtAtributo = new JTextField();
		private final JComboBox<String> cmbEstado = new JComboBox<String>(nombres(EstadoVehiculoEnum.values()));
		private final JLabel lblAtributo;
		private final JButton btnGuardar = estiloPrimario(new JButton());
		private final JButton btnCancelar = new JButton("Cancelar");

		VehiculoDialog(VehiculosPanel panel, Vehiculo vehiculo) {
			super(panel.ventana(), vehiculo == null ? "Nuevo vehículo" : "Editar vehículo", true);
			this.panel = panel;
			this.vehiculo = vehiculo;

			JPanel formulario = new JPanel(new GridBagLayout());
			formulario.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
			agregarCampo(formulario, 0, "Matrícula", txtMatricula);
			agregarCampo(formulario, 1, "Tipo", cmbTipo);
			agregarCampo(formulario, 2, "Marca", txtMarca);
			agregarCampo(formulario, 3, "Modelo", txtModelo);
			agregarCampo(formulario, 4, "Año de lanzamiento", txtAnio);
			agregarCampo(formulario, 5, "Kilometraje", txtKilometraje);
			agregarCampo(formulario, 6, "Transmisión", cmbTransmision);
			agregarCampo(formulario, 7, "Valoración de mercado (RD$)", txtValoracion);
			lblAtributo = agregarCampo(formulario, 8, "", txtAtributo);
			agregarCampo(formulario, 9, "Estado", cmbEstado);

			if (vehiculo == null) {
				cmbEstado.setSelectedIndex(EstadoVehiculoEnum.DISPONIBLE.ordinal());
				cmbEstado.setEnabled(false);
			} else {
				txtMatricula.setText(vehiculo.getMatricula());
				cmbTipo.setSelectedIndex(vehiculo.getTipoVehiculo().ordinal());
				txtMarca.setText(vehiculo.getMarca());
				txtModelo.setText(vehiculo.getModelo());
				txtAnio.setText(String.valueOf(vehiculo.getAnioLanzamiento()));
				txtKilometraje.setText(String.valueOf(vehiculo.getKilometraje()));
				cmbTransmision.setSelectedIndex(vehiculo.getTipoTransmision().ordinal());
				txtValoracion.setText(vehiculo.getValoracionDeMercado().toPlainString());
				txtAtributo.setText(String.valueOf(vehiculo.getAtributoEspecifico()));
				cmbEstado.setSelectedIndex(vehiculo.getEstado().ordinal());
				txtMatricula.setEnabled(false);
				cmbTipo.setEnabled(false);

				cmbEstado.setEnabled(vehiculo.getEstado() != EstadoVehiculoEnum.ALQUILADO);
			}
			actualizarEtiquetaAtributo();
			cmbTipo.addActionListener(this);

			btnGuardar.setText(vehiculo == null ? "Crear" : "Guardar cambios");
			btnGuardar.addActionListener(this);
			btnCancelar.addActionListener(this);
			JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
			botones.add(btnCancelar);
			botones.add(btnGuardar);

			getContentPane().add(formulario, BorderLayout.CENTER);
			getContentPane().add(botones, BorderLayout.SOUTH);
			getRootPane().setDefaultButton(btnGuardar);
			pack();
			setLocationRelativeTo(panel.ventana());
		}

		private void actualizarEtiquetaAtributo() {
			lblAtributo.setText(TipoVehiculoEnum.values()[cmbTipo.getSelectedIndex()].getNombreAtributoAdicional());
		}

		@Override
		public void actionPerformed(ActionEvent e) {
			if (e.getSource() == cmbTipo) {
				actualizarEtiquetaAtributo();
			} else if (e.getSource() == btnGuardar) {
				guardar();
			} else {
				dispose();
			}
		}

		private void guardar() {
			TipoVehiculoEnum tipo = TipoVehiculoEnum.values()[cmbTipo.getSelectedIndex()];
			TransmisionVehiculoEnum transmision = TransmisionVehiculoEnum.values()[cmbTransmision.getSelectedIndex()];
			EstadoVehiculoEnum estado = EstadoVehiculoEnum.values()[cmbEstado.getSelectedIndex()];
			int anio;
			double kilometraje;
			BigDecimal valoracion;
			Number atributo;
			try {
				anio = Integer.parseInt(txtAnio.getText().trim());
				kilometraje = Double.parseDouble(txtKilometraje.getText().trim());
				valoracion = new BigDecimal(txtValoracion.getText().trim());
				atributo = tipo == TipoVehiculoEnum.CAMIONETA ? (Number) Double.valueOf(txtAtributo.getText().trim())
						: (Number) Integer.valueOf(txtAtributo.getText().trim());
			} catch (NumberFormatException ex) {
				mostrarError(this, "Año, kilometraje, valoración y " + lblAtributo.getText().toLowerCase() + " deben ser números válidos.");
				return;
			}

			String matricula = txtMatricula.getText().trim();
			String marca = txtMarca.getText().trim();
			String modelo = txtModelo.getText().trim();
			ResultadoOperacion<Void> resultado;
			if (vehiculo == null) {
				resultado = panel.crearVehiculo(matricula, marca, modelo, anio, kilometraje, valoracion, transmision, tipo, atributo);
			} else {
				resultado = panel.actualizarVehiculo(matricula, marca, modelo, anio, kilometraje, valoracion, estado, transmision, tipo, atributo);
			}
			if (mostrarResultado(this, resultado)) {
				panel.recargar();
				dispose();
			}
		}
	}
}
