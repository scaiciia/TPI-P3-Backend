package com.tp.jpa.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

/**
 * Categoría del catálogo. Es la dueña de la relación con sus productos,
 * por lo que la FK categoria_id vive en la tabla producto.
 */
@Entity
@Table(name = "categoria")
public class Categoria extends Base {

    private String nombre;

    private String descripcion;

    @OneToMany
    @JoinColumn(name = "categoria_id")
    private Set<Producto> productos = new HashSet<>();

    public void addProducto(Producto producto) {
        this.productos.add(producto);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Set<Producto> getProductos() {
        return productos;
    }

    public void setProductos(Set<Producto> productos) {
        this.productos = productos;
    }
}
