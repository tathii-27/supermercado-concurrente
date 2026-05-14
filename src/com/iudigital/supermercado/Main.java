package com.iudigital.supermercado;

import com.iudigital.supermercado.ui.VentanaPrincipal;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la aplicación.
 * Usa SwingUtilities.invokeLater para garantizar que la UI se construya
 * en el hilo de despacho de eventos de Swing (EDT).
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}