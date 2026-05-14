package com.iudigital.supermercado.ui;

import com.iudigital.supermercado.model.Cliente;
import com.iudigital.supermercado.service.SimulacionService;
import com.iudigital.supermercado.util.GeneradorDatos;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

/**
 * Ventana principal de la aplicación.
 * Maneja la interacción con el usuario y orquesta la simulación.
 */
public class VentanaPrincipal extends JFrame {
    private SimulacionService simulacionService;
    private PanelLog panelLog;
    private JTextArea areaClientes;
    private JSpinner spinnerCajeras;
    private JButton btnCargarEjemplo;
    private JButton btnIniciar;
    private JButton btnLimpiar;
    private JLabel lblTiempoTotal;

    public VentanaPrincipal() {
        inicializarComponentes();
        configurarVentana();
        inicializarServicio();
    }

    private void inicializarComponentes() {
        setTitle("🏪 Simulador de Cobro Concurrente - Supermercado IUDigital");
        setLayout(new BorderLayout(10, 10));

        // Panel superior (controles)
        JPanel panelSuperior = crearPanelControles();
        add(panelSuperior, BorderLayout.NORTH);

        // Panel central (split)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.35);
        splitPane.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Panel izquierdo: lista de clientes
        areaClientes = new JTextArea();
        areaClientes.setEditable(false);
        areaClientes.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollClientes = new JScrollPane(areaClientes);
        scrollClientes.setBorder(new TitledBorder("👥 Clientes en cola"));
        splitPane.setLeftComponent(scrollClientes);

        // Panel derecho: log
        panelLog = new PanelLog();
        splitPane.setRightComponent(panelLog);

        add(splitPane, BorderLayout.CENTER);

        // Panel inferior (estado)
        JPanel panelInferior = crearPanelEstado();
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JPanel crearPanelControles() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBorder(new EmptyBorder(10, 10, 5, 10));

        panel.add(new JLabel("Cajeras:"));
        spinnerCajeras = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        spinnerCajeras.setPreferredSize(new Dimension(60, 25));
        panel.add(spinnerCajeras);

        btnCargarEjemplo = new JButton("📦 Cargar datos de ejemplo");
        btnIniciar = new JButton("🚀 Iniciar simulación");
        btnLimpiar = new JButton("🗑️ Limpiar todo");

        btnIniciar.setEnabled(false);
        btnIniciar.setBackground(new Color(0, 150, 0));
        btnIniciar.setForeground(Color.WHITE);

        panel.add(btnCargarEjemplo);
        panel.add(btnIniciar);
        panel.add(btnLimpiar);

        // Acciones
        btnCargarEjemplo.addActionListener(e -> cargarDatosEjemplo());
        btnIniciar.addActionListener(e -> iniciarSimulacion());
        btnLimpiar.addActionListener(e -> limpiarTodo());

        return panel;
    }

    private JPanel crearPanelEstado() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBorder(new EmptyBorder(5, 10, 10, 10));
        
        lblTiempoTotal = new JLabel("⏱️ Sin simulación");
        lblTiempoTotal.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(lblTiempoTotal);
        
        return panel;
    }

    private void configurarVentana() {
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void inicializarServicio() {
        // Consumer para recibir logs desde los hilos
        simulacionService = new SimulacionService(mensaje -> {
            SwingUtilities.invokeLater(() -> {
                if (mensaje.contains("✅") || mensaje.contains("Completado")) {
                    panelLog.appendExito(mensaje + "\n");
                } else if (mensaje.contains("❌") || mensaje.contains("Error")) {
                    panelLog.appendError(mensaje + "\n");
                } else if (mensaje.contains("🟢") || mensaje.contains("INICIANDO")) {
                    panelLog.appendInfo(mensaje + "\n");
                } else {
                    panelLog.appendNormal(mensaje + "\n");
                }
            });
        });
    }

    private void cargarDatosEjemplo() {
        GeneradorDatos.cargarClientesEjemplo(simulacionService);
        actualizarListaClientes();
        panelLog.clear();
        lblTiempoTotal.setText("⏱️ Datos cargados. Listo para simular.");
        btnIniciar.setEnabled(true);
        
        JOptionPane.showMessageDialog(this, 
                "✅ Datos de ejemplo cargados correctamente\n" +
                "5 clientes en cola listos para procesar", 
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualizarListaClientes() {
        StringBuilder sb = new StringBuilder();
        for (Cliente c : simulacionService.getClientes()) {
            sb.append(c.toString()).append("\n");
            sb.append("─".repeat(40)).append("\n");
        }
        if (simulacionService.getClientes().isEmpty()) {
            sb.append("No hay clientes cargados.\n");
            sb.append("Haz clic en 'Cargar datos de ejemplo' para comenzar.");
        }
        areaClientes.setText(sb.toString());
    }

    private void iniciarSimulacion() {
        int numCajeras = (int) spinnerCajeras.getValue();
        
        // Deshabilitar botones durante la simulación
        btnIniciar.setEnabled(false);
        btnCargarEjemplo.setEnabled(false);
        btnLimpiar.setEnabled(false);
        spinnerCajeras.setEnabled(false);
        
        panelLog.clear();
        lblTiempoTotal.setText("⏳ Simulando...");
        
        // Ejecutar en hilo aparte para no bloquear UI
        new Thread(() -> {
            boolean exito = simulacionService.ejecutar(numCajeras);
            
            SwingUtilities.invokeLater(() -> {
                if (exito) {
                    lblTiempoTotal.setText(String.format("✅ Tiempo total: %d ms (%.2f seg)", 
                            simulacionService.getTiempoTotalSimulacion(),
                            simulacionService.getTiempoTotalSimulacion() / 1000.0));
                } else {
                    lblTiempoTotal.setText("❌ Simulación fallida");
                }
                
                btnIniciar.setEnabled(true);
                btnCargarEjemplo.setEnabled(true);
                btnLimpiar.setEnabled(true);
                spinnerCajeras.setEnabled(true);
            });
        }).start();
    }

    private void limpiarTodo() {
        simulacionService.limpiarClientes();
        actualizarListaClientes();
        panelLog.clear();
        lblTiempoTotal.setText("🗑️ Todo limpiado. Carga nuevos datos.");
        btnIniciar.setEnabled(false);
    }
}