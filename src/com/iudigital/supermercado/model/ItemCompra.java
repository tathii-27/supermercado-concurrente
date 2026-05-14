package com.iudigital.supermercado.model;

/**
 * Representa la compra de un producto en una cantidad específica.
 * Inmutable.
 */
public final class ItemCompra {
    private final Producto producto;
    private final int cantidad;

    public ItemCompra(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    
    public double getSubtotal() {
        return producto.calcularSubtotal(cantidad);
    }
    
    public int getTiempoTotalEscaneo() {
        return producto.getTiempoEscaneoMs() * cantidad;
    }

    @Override
    public String toString() {
        return String.format("  • %s x%d → $%.2f (%d ms)", 
                producto.getNombre(), cantidad, getSubtotal(), getTiempoTotalEscaneo());
    }
}