package com.tp.jpa.repository;

import com.tp.jpa.model.Base;
import com.tp.jpa.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio genérico con las operaciones CRUD comunes a todas las entidades.
 * Cada método abre su propio EntityManager y lo cierra en un bloque finally.
 */
public abstract class BaseRepository<T extends Base> {

    private final Class<T> entityClass;

    protected BaseRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    /**
     * Alta o actualización. Si el id es null usa persist(); si ya tiene id usa merge().
     * Retorna la entidad gestionada, desde la cual debe leerse el ID generado en un alta.
     */
    public T guardar(T entity) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T resultado;
            if (entity.getId() == null) {
                em.persist(entity);
                resultado = entity;
            } else {
                resultado = em.merge(entity);
            }
            tx.commit();
            return resultado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    public Optional<T> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(entityClass, id));
        } finally {
            em.close();
        }
    }

    public List<T> listarActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // JPQL: lista todos los registros no dados de baja lógica.
            // Se usa el nombre simple de la clase para que sirva para cualquier entidad.
            String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e WHERE e.eliminado = false";
            return em.createQuery(jpql, entityClass).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Baja lógica: marca eliminado = true sin borrar el registro de la base.
     * Retorna false si el id no existe o si el registro ya estaba dado de baja.
     */
    public boolean eliminarLogico(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T entity = em.find(entityClass, id);
            if (entity == null || entity.isEliminado()) {
                tx.rollback();
                return false;
            }
            entity.setEliminado(true);
            em.merge(entity);
            tx.commit();
            return true;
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
