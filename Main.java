package Taller2PAvanzada;

import javax.swing.SwingUtilities;

public class Main {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			VentanaCuentaAhorro ventana = new VentanaCuentaAhorro();
			ventana.setVisible(true);
		});
	}
}
