package com.iudigital.supermercado.model;

/**
 * Producto del supermercado.
 * Inmutable: una vez creado, no cambia.
 */
public final class Producto {
    private final String nombre;
    private final double precio;
    private final int tiempoEscaneoMs;  // Tiempo que tarda la cajera en escanear este producto

    public Producto(String nombre, double precio, int tiempoEscaneoMs) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser positivo");
        }
        if (tiempoEscaneoMs <= 0) {
            throw new IllegalArgumentException("El tiempo de escaneo debe ser positivo");
        }
        this.nombre = nombre;
        this.precio = precio;
        this.tiempoEscaneoMs = tiempoEscaneoMs;
    }

    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getTiempoEscaneoMs() { return tiempoEscaneoMs; }

    public double calcularSubtotal(int cantidad) {
        return precio * cantidad;
    }

    @Override
    public String toString() {
        return String.format("%s - $%.2f (%d ms/unidad)", nombre, precio, tiempoEscaneoMs);
    }
}