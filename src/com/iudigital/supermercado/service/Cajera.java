package com.iudigital.supermercado.service;

import com.iudigital.supermercado.model.Cliente;
import com.iudigital.supermercado.model.ItemCompra;
import java.util.function.Consumer;

/**
 * Representa una cajera que procesa la compra de un cliente.
 * Implementa Runnable para ejecutarse en un hilo independiente.
 */
public class Cajera implements Runnable {
    private final int id;
    private final Cliente cliente;
    private final Consumer<String> logger;  // Callback para enviar mensajes
    private long tiempoInicio;
    private long tiempoFin;

    public Cajera(int id, Cliente cliente, Consumer<String> logger) {
        this.id = id;
        this.cliente = cliente;
        this.logger = logger;
    }

    @Override
    public void run() {
        tiempoInicio = System.currentTimeMillis();
        log(String.format("🟢 Cajera %d → Atendiendo Cliente %d", id, cliente.getId()));

        double total = 0;
        int orden = 1;

        for (ItemCompra item : cliente.getItems()) {
            int tiempoItem = item.getTiempoTotalEscaneo();
            
            // Simula el tiempo de escaneo
            try {
                Thread.sleep(tiempoItem);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log(String.format("❌ Cajera %d → Interrumpida mientras atendía a Cliente %d", id, cliente.getId()));
                return;
            }

            total += item.getSubtotal();
            log(String.format("   Cajera %d | Item %d: %s x%d → $%.2f (%d ms)", 
                    id, orden++, item.getProducto().getNombre(), 
                    item.getCantidad(), item.getSubtotal(), tiempoItem));
        }

        tiempoFin = System.currentTimeMillis();
        long tiempoAtencion = tiempoFin - tiempoInicio;
        
        log(String.format("✅ Cajera %d → Completado Cliente %d | Total: $%.2f | Atención: %d ms\n", 
                id, cliente.getId(), total, tiempoAtencion));
    }

    private void log(String mensaje) {
        if (logger != null) {
            logger.accept(mensaje);
        }
    }

    public long getTiempoAtencion() {
        return tiempoFin - tiempoInicio;
    }

    public int getIdCajera() {
        return id;
    }
}