package com.tp.jpa.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Artículo del catálogo. No declara la referencia a Categoria:
 * la relación es unidireccional y la administra Categoria.
 */
@Entity
@Table(name = "producto")
public class Producto extends Base {

    private String nombre;

    private Double precio;

    private String descripcion;

    private int stock;

    private String imagen;

    private Boolean disponible = true;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }
}
