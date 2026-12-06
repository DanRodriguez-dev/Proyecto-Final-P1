package vistas;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.intellijthemes.FlatArcDarkIJTheme;

import controladores.AlquilerControlador;
import controladores.ClienteControlador;
import controladores.VehiculoControlador;

public class VentanaPrincipal extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;

	private static final String VEHICULOS = "Vehículos";
	private static final String CLIENTES = "Clientes";
	private static final String ALQUILERES = "Alquileres";

	private final ClienteControlador clienteControlador;
	private final VehiculoControlador vehiculoControlador;
	private final AlquilerControlador alquilerControlador;

	private final CardLayout cardLayout = new CardLayout();
	private final JPanel contenedor = new JPanel(cardLayout);
	private final Map<String, PanelBase> paneles = new HashMap<String, PanelBase>();
	private final JCheckBox chkOscuro = new JCheckBox("Modo oscuro");
	private final JLabel lblEstado = new JLabel();

	public VentanaPrincipal(ClienteControlador clienteControlador, VehiculoControlador vehiculoControlador, AlquilerControlador alquilerControlador) {
		super("Sistema de Gestión de Alquiler de Vehículos");
		this.clienteControlador = clienteControlador;
		this.vehiculoControlador = vehiculoControlador;
		this.alquilerControlador = alquilerControlador;

		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setMinimumSize(new Dimension(1000, 620));
		setSize(1200, 740);
		setLocationRelativeTo(null);

		paneles.put(VEHICULOS, new VehiculosPanel(vehiculoControlador));
		paneles.put(CLIENTES, new ClientesPanel(clienteControlador));
		paneles.put(ALQUILERES, new AlquileresPanel(alquilerControlador, clienteControlador, vehiculoControlador));
		contenedor.add(paneles.get(VEHICULOS), VEHICULOS);
		contenedor.add(paneles.get(CLIENTES), CLIENTES);
		contenedor.add(paneles.get(ALQUILERES), ALQUILERES);

		getContentPane().add(crearMenu(), BorderLayout.WEST);
		getContentPane().add(contenedor, BorderLayout.CENTER);
		getContentPane().add(crearBarraEstado(), BorderLayout.SOUTH);

		mostrar(VEHICULOS);
	}

	public static void aplicarTema(boolean oscuro) {
		UIManager.put("OptionPane.yesButtonText", "Sí");
		UIManager.put("OptionPane.noButtonText", "No");
		UIManager.put("OptionPane.okButtonText", "Aceptar");
		UIManager.put("OptionPane.cancelButtonText", "Cancelar");
		UIManager.put("Button.arc", 8);
		UIManager.put("ToggleButton.arc", 8);
		UIManager.put("Button.margin", new Insets(7, 18, 7, 18));
		UIManager.put("ToggleButton.toolbar.selectedBackground", oscuro ? new Color(0x1E61B0) : new Color(0xE3EEFA));
		UIManager.put("ToggleButton.toolbar.selectedForeground", oscuro ? Color.WHITE : new Color(0x1B5FA3));
		if (oscuro) {
			FlatArcDarkIJTheme.setup();
		} else {
			FlatLightLaf.setup();
		}

		for (Window ventana : Window.getWindows()) {
			SwingUtilities.updateComponentTreeUI(ventana);
		}
	}

	private JPanel crearMenu() {
		JPanel menu = new JPanel();
		menu.setLayout(new BorderLayout());
		menu.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
		menu.setPreferredSize(new Dimension(190, 0));

		JPanel botones = new JPanel(new GridLayout(0, 1, 0, 6));
		ButtonGroup grupo = new ButtonGroup();
		botones.add(crearBotonMenu(VEHICULOS, grupo, true));
		botones.add(crearBotonMenu(CLIENTES, grupo, false));
		botones.add(crearBotonMenu(ALQUILERES, grupo, false));
		menu.add(botones, BorderLayout.NORTH);

		chkOscuro.addActionListener(this);
		menu.add(chkOscuro, BorderLayout.SOUTH);
		return menu;
	}

	private JToggleButton crearBotonMenu(String texto, ButtonGroup grupo, boolean seleccionado) {
		JToggleButton boton = new JToggleButton(texto, seleccionado);
		boton.putClientProperty("JButton.buttonType", "toolBarButton");
		boton.setHorizontalAlignment(JToggleButton.LEFT);
		boton.setPreferredSize(new Dimension(0, 44));
		boton.setFocusable(false);
		boton.addActionListener(this);
		grupo.add(boton);
		return boton;
	}

	private JPanel crearBarraEstado() {
		lblEstado.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
		JPanel barra = new JPanel(new BorderLayout());
		barra.add(lblEstado, BorderLayout.CENTER);
		return barra;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == chkOscuro) {
			aplicarTema(chkOscuro.isSelected());
		} else {
			mostrar(((JToggleButton) e.getSource()).getText());
		}
	}

	private void mostrar(String seccion) {
		cardLayout.show(contenedor, seccion);
		paneles.get(seccion).recargar();
		lblEstado.setText(paneles.get(seccion).resumen());
	}
}