package app;

import java.awt.EventQueue;
import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.UIManager;

import controladores.AlquilerControlador;
import controladores.ClienteControlador;
import controladores.VehiculoControlador;
import dao.AlquilerDAO;
import dao.ClienteDAO;
import dao.Conexion;
import dao.VehiculoDAO;
import vistas.VentanaPrincipal;
//import com.formdev.flatlaf.*;
import com.formdev.flatlaf.intellijthemes.FlatArcIJTheme;

public class Main {
	
	public static void main(String[] args) {
		 boolean modoClaroActivado = true;
		try {
			FlatArcIJTheme.setup();
			//FlatArcDarkIJTheme.setup();
			UIManager.put("Button.arc", 25);
			
			
			Conexion.getInstancia().getConexion();
			final ClienteDAO clienteDAO = new ClienteDAO();
			final VehiculoDAO vehiculoDAO = new VehiculoDAO();
			final AlquilerDAO alquilerDAO = new AlquilerDAO(clienteDAO, vehiculoDAO);
			
			final ClienteControlador clienteControlador = new ClienteControlador(clienteDAO,alquilerDAO);
			final VehiculoControlador vehiculoControlador = new VehiculoControlador(vehiculoDAO,alquilerDAO);
			final AlquilerControlador alquilerControlador = new AlquilerControlador(alquilerDAO);
			
			
			EventQueue.invokeLater(()->{
				VentanaPrincipal.aplicarTema(false);
				VentanaPrincipal framePrincipal = new VentanaPrincipal(clienteControlador, vehiculoControlador, alquilerControlador);
				framePrincipal.setVisible(true);
			});
		}catch(SQLException ex) {
			JOptionPane.showMessageDialog(null, "No se pudo iniciar la aplicacion. Ocurrio un error con la base de datos",
					"Error de conexion",JOptionPane.ERROR_MESSAGE);
			System.exit(1);
		}
		
		

	}

}
