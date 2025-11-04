import frontend.FenGUI;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la aplicación.
 */
public class Main {
    public static void main(String[] args) {
        // Inicia la aplicación lanzando la interfaz gráfica
        SwingUtilities.invokeLater(() -> new FenGUI());
    }
}