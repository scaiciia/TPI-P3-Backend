package com.tp.jpa.repository;

import com.tp.jpa.model.Categoria;
import com.tp.jpa.model.Producto;
import com.tp.jpa.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class ProductoRepository extends BaseRepository<Producto> {

    public ProductoRepository() {
        super(Producto.class);
    }

    /**
     * Alta de producto asociado a una categoría.
     * Como la relación es unidireccional y Categoria es la dueña de la FK
     * categoria_id, el producto se persiste y se agrega a la colección de la
     * categoría gestionada dentro de la misma transacción.
     */
    public Producto guardarEnCategoria(Producto producto, Long idCategoria) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Categoria categoria = em.find(Categoria.class, idCategoria);
            if (categoria == null || categoria.isEliminado()) {
                throw new IllegalArgumentException("La categoría seleccionada no existe o está dada de baja.");
            }
            if (producto.getId() != null) {
                throw new IllegalArgumentException("El producto ya tiene ID; use guardar() para actualizarlo.");
            }
            em.persist(producto);
            categoria.addProducto(producto);
            tx.commit();
            return producto;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }
}
