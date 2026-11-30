package app;

import java.awt.EventQueue;

import controladores.AlquilerControlador;
import controladores.ClienteControlador;
import controladores.VehiculoControlador;
import dao.AlquilerDAO;
import dao.ClienteDAO;
import dao.VehiculoDAO;
import vistas.VentanaPrincipal;

public class Main {

	public static void main(String[] args) {
		ClienteDAO clienteDAO = new ClienteDAO();
		VehiculoDAO vehiculoDAO = new VehiculoDAO();
		AlquilerDAO alquilerDAO = new AlquilerDAO();
		
		ClienteControlador clienteControlador = new ClienteControlador(clienteDAO);
		VehiculoControlador vehiculoControlador = new VehiculoControlador(vehiculoDAO);
		AlquilerControlador alquilerControlador = new AlquilerControlador(alquilerDAO);
		
		
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					VentanaPrincipal frame = new VentanaPrincipal(clienteControlador,vehiculoControlador,alquilerControlador);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

}
