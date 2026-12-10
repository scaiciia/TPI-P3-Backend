package com.tp.jpa.repository;

import com.tp.jpa.model.Categoria;
import com.tp.jpa.model.Producto;
import com.tp.jpa.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class CategoriaRepository extends BaseRepository<Categoria> {

    public CategoriaRepository() {
        super(Categoria.class);
    }

    /**
     * Consulta JPQL: retorna los productos activos de una categoría.
     * Como la relación es unidireccional y Categoria es la dueña, se navega
     * desde Categoria hacia su colección c.productos mediante JOIN.
     * Se filtra por el id de la categoría (parámetro nombrado :catId) y por
     * p.eliminado = false para excluir las bajas lógicas.
     */
    public List<Producto> buscarProductosPorCategoria(Long categoriaId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT p FROM Categoria c JOIN c.productos p "
                    + "WHERE c.id = :catId AND p.eliminado = false";
            return em.createQuery(jpql, Producto.class)
                    .setParameter("catId", categoriaId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Consulta JPQL: obtiene la categoría a la que pertenece un producto.
     * Se navega desde Categoria hacia su colección de productos (relación
     * unidireccional). Se usa para poder mostrar el nombre de la categoría
     * en los listados sin agregar una referencia inversa en Producto.
     */
    public Optional<Categoria> buscarCategoriaDeProducto(Long idProducto) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT c FROM Categoria c JOIN c.productos p WHERE p.id = :pid";
            List<Categoria> resultado = em.createQuery(jpql, Categoria.class)
                    .setParameter("pid", idProducto)
                    .getResultList();
            return resultado.isEmpty() ? Optional.empty() : Optional.of(resultado.get(0));
        } finally {
            em.close();
        }
    }
}
