package vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import com.formdev.flatlaf.FlatLaf;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import modelos.EstadoAlquilerEnum;
import modelos.EstadoClienteEnum;
import modelos.EstadoVehiculoEnum;
import util.ResultadoOperacion;

abstract class PanelBase extends JPanel implements ActionListener, DocumentListener, ListSelectionListener {
	private static final long serialVersionUID = 1L;

	static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

	protected final JPanel cabecera = new JPanel();

	protected PanelBase(String titulo) {
		super(new BorderLayout(0, 10));
		setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));

		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 20f));
		lblTitulo.setAlignmentX(LEFT_ALIGNMENT);

		cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
		cabecera.add(lblTitulo);
		cabecera.add(Box.createVerticalStrut(10));
		add(cabecera, BorderLayout.NORTH);
	}

	abstract String resumen();

	abstract void recargar();

	void aplicarFiltros() {
	}

	void seleccionCambio() {
	}

	@Override
	public void insertUpdate(DocumentEvent e) {
		aplicarFiltros();
	}

	@Override
	public void removeUpdate(DocumentEvent e) {
		aplicarFiltros();
	}

	@Override
	public void changedUpdate(DocumentEvent e) {
		aplicarFiltros();
	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		if (!e.getValueIsAdjusting()) {
			seleccionCambio();
		}
	}

	protected static JPanel crearBarra(JComponent... componentes) {
		JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		barra.setAlignmentX(LEFT_ALIGNMENT);
		for (JComponent c : componentes) {
			barra.add(c);
		}
		return barra;
	}

	protected JButton boton(String texto) {
		JButton b = new JButton(texto);
		b.addActionListener(this);
		return b;
	}

	protected JButton botonPrimario(String texto) {
		return estiloPrimario(boton(texto));
	}

	protected JButton botonPeligro(String texto) {
		return estiloPeligro(boton(texto));
	}

	protected static JButton estiloPrimario(JButton b) {
		b.setBackground(new Color(0x2675BF));
		b.setForeground(Color.WHITE);
		return b;
	}

	protected static JButton estiloPeligro(JButton b) {
		b.setForeground(new Color(0xE53935));
		b.putClientProperty("JComponent.outline", "error");
		return b;
	}

	protected JTextField campoBusqueda(String placeholder) {
		JTextField campo = new JTextField(16);
		campo.putClientProperty("JTextField.placeholderText", placeholder);
		campo.getDocument().addDocumentListener(this);
		return campo;
	}

	protected JComboBox<String> combo(String... opciones) {
		JComboBox<String> cmb = new JComboBox<String>(opciones);
		cmb.addActionListener(this);
		return cmb;
	}

	protected JCheckBox casilla(String texto) {
		JCheckBox chk = new JCheckBox(texto);
		chk.addActionListener(this);
		return chk;
	}

	protected JTable crearTabla(String... columnas) {
		JTable tabla = new JTable(new DefaultTableModel(columnas, 0));
		tabla.setDefaultEditor(Object.class, null);
		tabla.setRowHeight(32);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabla.setFillsViewportHeight(true);
		tabla.getTableHeader().setReorderingAllowed(false);
		tabla.getSelectionModel().addListSelectionListener(this);
		return tabla;
	}

	protected static void vaciar(JTable tabla) {
		((DefaultTableModel) tabla.getModel()).setRowCount(0);
	}

	protected static void agregarFila(JTable tabla, Object... celdas) {
		((DefaultTableModel) tabla.getModel()).addRow(celdas);
	}

	protected static void anchos(JTable tabla, int... anchos) {
		for (int i = 0; i < anchos.length; i++) {
			tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
		}
	}

	protected static void columnaEstado(JTable tabla, int columna) {
		tabla.getColumnModel().getColumn(columna).setCellRenderer(new RendererEstado());
	}

	protected static JLabel agregarCampo(JPanel formulario, int fila, String etiqueta, JComponent campo) {
		GridBagConstraints c = new GridBagConstraints();
		c.gridx = 0;
		c.gridy = fila;
		c.anchor = GridBagConstraints.WEST;
		c.insets = new Insets(5, 0, 5, 14);
		JLabel lblEtiqueta = new JLabel(etiqueta);
		formulario.add(lblEtiqueta, c);

		c = new GridBagConstraints();
		c.gridx = 1;
		c.gridy = fila;
		c.weightx = 1;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.insets = new Insets(5, 0, 5, 0);
		formulario.add(campo, c);
		return lblEtiqueta;
	}

	protected Frame ventana() {
		return (Frame) SwingUtilities.getWindowAncestor(this);
	}

	protected static boolean mostrarResultado(Component padre, ResultadoOperacion<?> resultado) {
		if (resultado.fueOperacionExitosa()) {
			return true;
		}
		mostrarError(padre, resultado.getMensajeOperacion());
		return false;
	}

	protected static void mostrarError(Component padre, String mensaje) {
		JOptionPane.showMessageDialog(padre, mensaje, "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
	}

	protected static String amigable(Object valor) {
		String texto = valor.toString().toLowerCase().replace('_', ' ');
		texto = Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
		return texto.replace("Automatica", "Automática");
	}

	protected static String[] nombres(Object[] valores) {
		String[] textos = new String[valores.length];
		for (int i = 0; i < valores.length; i++) {
			textos[i] = amigable(valores[i]);
		}
		return textos;
	}

	protected static String dinero(BigDecimal monto) {
		return String.format(Locale.US, "RD$ %,.2f", monto);
	}

	protected static String textoDesglose(Map<String, BigDecimal> desglose, String separador) {
		StringBuilder texto = new StringBuilder();
		for (Map.Entry<String, BigDecimal> linea : desglose.entrySet()) {
			if (texto.length() > 0) {
				texto.append(separador);
			}
			texto.append(linea.getKey()).append(": ").append(dinero(linea.getValue()));
		}
		return texto.toString();
	}

	protected static boolean contiene(String texto, String... campos) {
		for (String campo : campos) {
			if (campo.toLowerCase().contains(texto.toLowerCase())) {
				return true;
			}
		}
		return false;
	}

	protected static class CampoFecha extends DatePicker {
		private static final long serialVersionUID = 1L;

		CampoFecha() {
			super(crearAjustes());
		}

		private static DatePickerSettings crearAjustes() {
			DatePickerSettings ajustes = new DatePickerSettings();
			ajustes.setFormatForDatesCommonEra("dd/MM/yyyy");
			return ajustes;
		}

		LocalDate getFecha() {
			return getDate();
		}

		void setFecha(LocalDate fecha) {
			setDate(fecha);
		}
	}

	private record ColorPastilla(Color fondo, Color texto) {}

	private static ColorPastilla colorDe(Object estado) {
		boolean oscuro = FlatLaf.isLafDark();
		if (estado == EstadoVehiculoEnum.DISPONIBLE || estado == EstadoClienteEnum.ACTIVO || estado == EstadoAlquilerEnum.FINALIZADO) {
			return oscuro ? new ColorPastilla(new Color(0x2F5A41), new Color(0xA8E0BD)) : new ColorPastilla(new Color(0xDFF3E4), new Color(0x1D6B37));
		}
		if (estado == EstadoVehiculoEnum.ALQUILADO || estado == EstadoAlquilerEnum.ACTIVO) {
			return oscuro ? new ColorPastilla(new Color(0x5E4A1E), new Color(0xF2C879)) : new ColorPastilla(new Color(0xFDECCD), new Color(0x8A5A00));
		}
		return oscuro ? new ColorPastilla(new Color(0x4F5565), new Color(0xB7BECA)) : new ColorPastilla(new Color(0xE6E8EB), new Color(0x59616A));
	}

	private static class RendererEstado extends JPanel implements TableCellRenderer {
		private static final long serialVersionUID = 1L;
		private String texto = "";
		private ColorPastilla color;

		@Override
		public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada, boolean foco, int fila, int columna) {
			setBackground(seleccionada ? tabla.getSelectionBackground() : tabla.getBackground());
			texto = amigable(valor);
			color = colorDe(valor);
			return this;
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g2.setFont(getFont().deriveFont(Font.BOLD, 11.5f));
			FontMetrics medidas = g2.getFontMetrics();

			int ancho = medidas.stringWidth(texto) + 20;
			int alto = medidas.getHeight() + 6;
			int x = 8;
			int y = (getHeight() - alto) / 2;
			g2.setColor(color.fondo());
			g2.fillRoundRect(x, y, ancho, alto, alto, alto);
			g2.setColor(color.texto());
			g2.drawString(texto, x + 10, y + 3 + medidas.getAscent());
			g2.dispose();
		}
	}
}
