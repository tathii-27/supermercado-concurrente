package com.iudigital.supermercado.util;

import com.iudigital.supermercado.model.Cliente;
import com.iudigital.supermercado.model.Producto;

/**
 * Fábrica de datos de ejemplo para la simulación.
 */
public final class GeneradorDatos {
    
    private GeneradorDatos() {} // Previene instanciación
    
    /**
     * Crea productos de ejemplo típicos de un supermercado.
     */
    public static Producto[] getProductosBase() {
        return new Producto[] {
            new Producto("🥖 Pan Francés", 1.50, 400),
            new Producto("🥛 Leche Entera (1L)", 2.30, 600),
            new Producto("🥚 Huevos (docena)", 3.20, 500),
            new Producto("🍚 Arroz (1kg)", 1.80, 500),
            new Producto("🍗 Pollo Entero", 5.50, 900),
            new Producto("🧀 Queso Fresco (500g)", 4.20, 700),
            new Producto("🍎 Manzana Roja (kg)", 2.10, 300),
            new Producto("☕ Café Molido (500g)", 6.30, 800)
        };
    }
    
    /**
     * Genera un cliente con una compra típica.
     */
    public static Cliente generarClienteTipoA(int id) {
        Producto[] productos = getProductosBase();
        Cliente cliente = new Cliente(id);
        cliente.agregarItem(productos[0], 2);  // Pan
        cliente.agregarItem(productos[1], 1);  // Leche
        cliente.agregarItem(productos[4], 1);  // Pollo
        return cliente;
    }
    
    /**
     * Genera un cliente con compra de despensa.
     */
    public static Cliente generarClienteTipoB(int id) {
        Producto[] productos = getProductosBase();
        Cliente cliente = new Cliente(id);
        cliente.agregarItem(productos[2], 1);  // Huevos
        cliente.agregarItem(productos[3], 2);  // Arroz
        cliente.agregarItem(productos[5], 1);  // Queso
        cliente.agregarItem(productos[7], 1);  // Café
        return cliente;
    }
    
    /**
     * Genera un cliente con compra pequeña (rápida).
     */
    public static Cliente generarClienteTipoC(int id) {
        Producto[] productos = getProductosBase();
        Cliente cliente = new Cliente(id);
        cliente.agregarItem(productos[0], 1);  // Pan
        cliente.agregarItem(productos[6], 2);  // Manzanas
        return cliente;
    }
    
    /**
     * Carga 3 clientes de ejemplo en el servicio.
     */
    public static void cargarClientesEjemplo(com.iudigital.supermercado.service.SimulacionService service) {
        service.limpiarClientes();
        service.agregarCliente(generarClienteTipoA(1));
        service.agregarCliente(generarClienteTipoB(2));
        service.agregarCliente(generarClienteTipoC(3));
        service.agregarCliente(generarClienteTipoA(4));
        service.agregarCliente(generarClienteTipoC(5));
    }
}
