package vistas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import controladores.ClienteControlador;
import modelos.Cliente;
import modelos.EstadoClienteEnum;
import util.ResultadoOperacion;

class ClientesPanel extends PanelBase {
	private static final long serialVersionUID = 1L;
	private static final int COLUMNA_ESTADO = 7;

	private final ClienteControlador clienteControlador;

	private List<Cliente> clientes = new ArrayList<Cliente>();
	private final List<Cliente> visibles = new ArrayList<Cliente>();

	private final JTextField txtBuscar = campoBusqueda("Buscar cliente…");
	private final JCheckBox chkInactivos = casilla("Ver inactivos");
	private final JButton btnNuevo = botonPrimario("Nuevo cliente");
	private final JButton btnEditar = boton("Editar");
	private final JButton btnEstado = boton("Deshabilitar");
	private final JButton btnEliminar = botonPeligro("Eliminar");

	private final JTable tabla = crearTabla("Cédula", "Nombres", "Apellidos", "Correo", "Teléfono", "Licencia", "Vence", "Estado");

	ClientesPanel(ClienteControlador clienteControlador) {
		super("Clientes");
		this.clienteControlador = clienteControlador;

		cabecera.add(crearBarra(txtBuscar, chkInactivos, btnNuevo, btnEditar, btnEstado, btnEliminar));
		columnaEstado(tabla, COLUMNA_ESTADO);
		anchos(tabla, 110, 110, 110, 200, 110, 110, 90, 100);
		add(new JScrollPane(tabla), BorderLayout.CENTER);

		recargar();
	}

	@Override
	void recargar() {
		clientes = obtenerClientes();
		aplicarFiltros();
	}

	@Override
	void aplicarFiltros() {
		String texto = txtBuscar.getText().trim();

		vaciar(tabla);
		visibles.clear();
		for (Cliente c : clientes) {
			if (!contiene(texto, c.getCedula(), c.getNombres(), c.getApellidos(), c.getCorreo())) {
				continue;
			}
			if (c.getEstadoCliente() == EstadoClienteEnum.INACTIVO && !chkInactivos.isSelected()) {
				continue;
			}
			visibles.add(c);
			agregarFila(tabla, c.getCedula(), c.getNombres(), c.getApellidos(), c.getCorreo(), c.getNumeroTelefonico(),
					c.getNumeroLicenciaConducir(), c.getVencimientoLicencia().format(FECHA), c.getEstadoCliente());
		}
		seleccionCambio();
	}

	private Cliente clienteSeleccionado() {
		int fila = tabla.getSelectedRow();
		return fila < 0 ? null : visibles.get(fila);
	}

	@Override
	void seleccionCambio() {
		Cliente c = clienteSeleccionado();
		btnEditar.setEnabled(c != null);
		btnEstado.setEnabled(c != null);
		btnEliminar.setEnabled(c != null);
		if (c != null) {
			btnEstado.setText(c.getEstadoCliente() == EstadoClienteEnum.INACTIVO ? "Habilitar" : "Deshabilitar");
		}
	}

	@Override
	String resumen() {
		int activos = 0;
		for (Cliente c : clientes) {
			if (c.getEstadoCliente() == EstadoClienteEnum.ACTIVO) {
				activos++;
			}
		}
		return clientes.size() + " clientes   ·   " + activos + " activos   ·   " + (clientes.size() - activos) + " inactivos";
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origen = e.getSource();
		if (origen == btnNuevo) {
			new ClienteDialog(this, null).setVisible(true);
		} else if (origen == btnEditar) {
			new ClienteDialog(this, clienteSeleccionado()).setVisible(true);
		} else if (origen == btnEstado) {
			cambiarEstadoSeleccionado();
		} else if (origen == btnEliminar) {
			eliminarSeleccionado();
		} else {
			aplicarFiltros();
		}
	}

	private void cambiarEstadoSeleccionado() {
		Cliente c = clienteSeleccionado();
		ResultadoOperacion<Void> resultado;
		if (c.getEstadoCliente() == EstadoClienteEnum.INACTIVO) {
			resultado = habilitarCliente(c.getCedula());
		} else {
			resultado = deshabilitarCliente(c.getCedula());
		}
		if (mostrarResultado(this, resultado)) {
			recargar();
		}
	}

	private void eliminarSeleccionado() {
		Cliente c = clienteSeleccionado();
		int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar al cliente " + c.getNombreCompleto() + "?\nEsta acción no se puede deshacer.",
				"Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (respuesta == JOptionPane.YES_OPTION && mostrarResultado(this, eliminarCliente(c.getCedula()))) {
			recargar();
		}
	}

	private List<Cliente> obtenerClientes() {
		return clienteControlador.obtenerTodos();
	}

	ResultadoOperacion<Void> crearCliente(String cedula, String nombres, String apellidos, String correo, String telefono,
			String licencia, LocalDate vencimiento) {
		return clienteControlador.crear(cedula, nombres, apellidos, correo, telefono, licencia, vencimiento, EstadoClienteEnum.ACTIVO);
	}

	ResultadoOperacion<Void> actualizarCliente(String cedula, String nombres, String apellidos, String correo, String telefono,
			String licencia, LocalDate vencimiento) {
		return clienteControlador.actualizar(cedula, nombres, apellidos, correo, telefono, licencia, vencimiento);
	}

	private ResultadoOperacion<Void> habilitarCliente(String cedula) {
		return clienteControlador.habilitar(cedula);
	}

	private ResultadoOperacion<Void> deshabilitarCliente(String cedula) {
		return clienteControlador.deshabilitar(cedula);
	}

	private ResultadoOperacion<Void> eliminarCliente(String cedula) {
		return clienteControlador.eliminar(cedula);
	}

	private static class ClienteDialog extends JDialog implements ActionListener {
		private static final long serialVersionUID = 1L;

		private final ClientesPanel panel;
		private final Cliente cliente;

		private final JTextField txtCedula = new JTextField(18);
		private final JTextField txtNombres = new JTextField();
		private final JTextField txtApellidos = new JTextField();
		private final JTextField txtCorreo = new JTextField();
		private final JTextField txtTelefono = new JTextField();
		private final JTextField txtLicencia = new JTextField();
		private final CampoFecha txtVencimiento = new CampoFecha();
		private final JButton btnGuardar = estiloPrimario(new JButton());
		private final JButton btnCancelar = new JButton("Cancelar");

		ClienteDialog(ClientesPanel panel, Cliente cliente) {
			super(panel.ventana(), cliente == null ? "Nuevo cliente" : "Editar cliente", true);
			this.panel = panel;
			this.cliente = cliente;

			JPanel formulario = new JPanel(new GridBagLayout());
			formulario.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
			agregarCampo(formulario, 0, "Cédula", txtCedula);
			agregarCampo(formulario, 1, "Nombres", txtNombres);
			agregarCampo(formulario, 2, "Apellidos", txtApellidos);
			agregarCampo(formulario, 3, "Correo", txtCorreo);
			agregarCampo(formulario, 4, "Teléfono", txtTelefono);
			agregarCampo(formulario, 5, "Licencia de conducir", txtLicencia);
			agregarCampo(formulario, 6, "Vencimiento de licencia", txtVencimiento);

			if (cliente != null) {
				txtCedula.setText(cliente.getCedula());
				txtNombres.setText(cliente.getNombres());
				txtApellidos.setText(cliente.getApellidos());
				txtCorreo.setText(cliente.getCorreo());
				txtTelefono.setText(cliente.getNumeroTelefonico());
				txtLicencia.setText(cliente.getNumeroLicenciaConducir());
				txtVencimiento.setFecha(cliente.getVencimientoLicencia());
				txtCedula.setEnabled(false);
				txtLicencia.setEnabled(false);
			}

			btnGuardar.setText(cliente == null ? "Crear" : "Guardar cambios");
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

		@Override
		public void actionPerformed(ActionEvent e) {
			if (e.getSource() == btnGuardar) {
				guardar();
			} else {
				dispose();
			}
		}

		private void guardar() {
			LocalDate vencimiento = txtVencimiento.getFecha();
			if (vencimiento == null) {
				mostrarError(this, "El vencimiento de la licencia debe ser una fecha válida (dd/MM/aaaa).");
				return;
			}

			String cedula = txtCedula.getText().trim();
			String nombres = txtNombres.getText().trim();
			String apellidos = txtApellidos.getText().trim();
			String correo = txtCorreo.getText().trim();
			String telefono = txtTelefono.getText().trim();
			String licencia = txtLicencia.getText().trim();
			ResultadoOperacion<Void> resultado;
			if (cliente == null) {
				resultado = panel.crearCliente(cedula, nombres, apellidos, correo, telefono, licencia, vencimiento);
			} else {
				resultado = panel.actualizarCliente(cedula, nombres, apellidos, correo, telefono, licencia, vencimiento);
			}
			if (mostrarResultado(this, resultado)) {
				panel.recargar();
				dispose();
			}
		}
	}
}
