package com.tp.jpa.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Línea de un pedido. Conoce al Producto que representa, pero no declara
 * la referencia al Pedido: la FK pedido_id la administra Pedido.
 */
@Entity
@Table(name = "detalle_pedido")
public class DetallePedido extends Base {

    private int cantidad;

    private Double subtotal;

    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto;

    public void calcularSubtotal() {
        if (producto == null || producto.getPrecio() == null) {
            this.subtotal = 0.0;
            return;
        }
        this.subtotal = this.cantidad * producto.getPrecio();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }
}
