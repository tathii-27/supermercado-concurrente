package com.iudigital.supermercado.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cliente con su carrito de compras.
 */
public class Cliente {
    private final int id;
    private final List<ItemCompra> items;
    private final long tiempoLlegada;

    public Cliente(int id) {
        this.id = id;
        this.items = new ArrayList<>();
        this.tiempoLlegada = System.currentTimeMillis();
    }

    public void agregarItem(Producto producto, int cantidad) {
        items.add(new ItemCompra(producto, cantidad));
    }

    public int getId() { return id; }
    public List<ItemCompra> getItems() { return Collections.unmodifiableList(items); }
    public long getTiempoLlegada() { return tiempoLlegada; }

    public double getTotalCompra() {
        return items.stream().mapToDouble(ItemCompra::getSubtotal).sum();
    }

    public int getTiempoTotalEscaneo() {
        return items.stream().mapToInt(ItemCompra::getTiempoTotalEscaneo).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Cliente #%d | Total: $%.2f | Tiempo escaneo: %d ms\n", 
                id, getTotalCompra(), getTiempoTotalEscaneo()));
        for (ItemCompra item : items) {
            sb.append(item).append("\n");
        }
        return sb.toString();
    }
}