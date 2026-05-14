package com.iudigital.supermercado.service;

import com.iudigital.supermercado.model.Cliente;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Orquesta la simulación completa.
 * Maneja el pool de hilos y distribuye los clientes entre las cajeras.
 */
public class SimulacionService {
    private final List<Cliente> clientes;
    private final Consumer<String> logger;
    private ExecutorService executor;
    private List<Cajera> cajeras;
    private long tiempoTotalSimulacion;

    public SimulacionService(Consumer<String> logger) {
        this.clientes = new ArrayList<>();
        this.logger = logger;
        this.cajeras = new ArrayList<>();
    }

    /**
     * Agrega un cliente a la simulación.
     */
    public void agregarCliente(Cliente cliente) {
        clientes.add(cliente);
    }

    /**
     * Limpia todos los clientes.
     */
    public void limpiarClientes() {
        clientes.clear();
    }

    /**
     * Obtiene la lista de clientes (solo lectura).
     */
    public List<Cliente> getClientes() {
        return new ArrayList<>(clientes);
    }

    /**
     * Ejecuta la simulación con el número especificado de cajeras.
     * @param numeroCajeras Número de cajeras concurrentes (hilos)
     * @return true si la simulación completó sin errores
     */
    public boolean ejecutar(int numeroCajeras) {
        if (clientes.isEmpty()) {
            logger.accept("⚠️ No hay clientes para procesar. Carga datos primero.");
            return false;
        }

        cajeras.clear();
        executor = Executors.newFixedThreadPool(numeroCajeras);
        
        logger.accept("\n" + "=".repeat(60));
        logger.accept("INICIANDO SIMULACIÓN");
        logger.accept(String.format("Cajeras disponibles: %d | Clientes en cola: %d", numeroCajeras, clientes.size()));
        logger.accept("=".repeat(60) + "\n");

        long inicioGlobal = System.currentTimeMillis();

        // Distribución round-robin: cliente i va a la cajera (i % numeroCajeras)
        for (int i = 0; i < clientes.size(); i++) {
            int idCajera = (i % numeroCajeras) + 1;
            Cajera cajera = new Cajera(idCajera, clientes.get(i), logger);
            cajeras.add(cajera);
            executor.submit(cajera);
        }

        executor.shutdown();
        
        try {
            // Espera máxima de 2 minutos por cada cliente (prevención)
            long maxWait = Math.max(30, clientes.size() * 5);
            boolean terminado = executor.awaitTermination(maxWait, TimeUnit.SECONDS);
            
            if (!terminado) {
                logger.accept("⚠️ Tiempo de espera agotado. Forzando terminación...");
                executor.shutdownNow();
                return false;
            }
        } catch (InterruptedException e) {
            logger.accept("❌ Simulación interrumpida: " + e.getMessage());
            Thread.currentThread().interrupt();
            return false;
        }

        tiempoTotalSimulacion = System.currentTimeMillis() - inicioGlobal;
        
        logger.accept("\n" + "=".repeat(60));
        logger.accept("SIMULACIÓN COMPLETADA");
        logger.accept(String.format("⏱️ Tiempo total: %d ms (%.2f segundos)", 
                tiempoTotalSimulacion, tiempoTotalSimulacion / 1000.0));
        
        // Resumen por cajera
        logger.accept("\n--- RESUMEN POR CAJERA ---");
        for (Cajera c : cajeras) {
            logger.accept(String.format("Cajera %d: Última atención completada en %d ms", 
                    c.getIdCajera(), c.getTiempoAtencion()));
        }
        
        // Tiempo teórico secuencial (para comparación)
        int tiempoSecuencial = clientes.stream().mapToInt(Cliente::getTiempoTotalEscaneo).sum();
        logger.accept("\n--- ANÁLISIS DE EFICIENCIA ---");
        logger.accept(String.format("Tiempo secuencial (1 cajera): %d ms (%.2f seg)", 
                tiempoSecuencial, tiempoSecuencial / 1000.0));
        logger.accept(String.format("Tiempo con %d cajeras: %d ms", numeroCajeras, tiempoTotalSimulacion));
        double speedup = (double) tiempoSecuencial / tiempoTotalSimulacion;
        logger.accept(String.format("Speedup: %.2fx", speedup));
        logger.accept("=".repeat(60) + "\n");
        
        return true;
    }

    public long getTiempoTotalSimulacion() {
        return tiempoTotalSimulacion;
    }
}
