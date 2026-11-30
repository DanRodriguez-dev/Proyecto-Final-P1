package vistas;

import java.awt.BorderLayout;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import controladores.AlquilerControlador;
import controladores.ClienteControlador;
import controladores.VehiculoControlador;

public class VentanaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private final ClienteControlador clienteControlador;
	private final VehiculoControlador vehiculoControlador;
	private final AlquilerControlador alquilerControlador;

	/**
	 * Create the frame.
	 */
	public VentanaPrincipal(ClienteControlador clienteControlador, VehiculoControlador vehiculoControlador, AlquilerControlador alquilerControlador) {
		
		this.clienteControlador = clienteControlador;
		this.vehiculoControlador = vehiculoControlador;
		this.alquilerControlador = alquilerControlador;
		
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);

	}

}
