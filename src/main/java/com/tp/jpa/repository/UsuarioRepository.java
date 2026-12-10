package com.tp.jpa.repository;

import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.Usuario;
import com.tp.jpa.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class UsuarioRepository extends BaseRepository<Usuario> {

    public UsuarioRepository() {
        super(Usuario.class);
    }

    /**
     * Consulta JPQL: busca un usuario activo por su dirección de correo electrónico.
     * Retorna Optional para manejar el caso en que el mail no esté registrado.
     */
    public Optional<Usuario> buscarPorMail(String mail) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT u FROM Usuario u WHERE u.mail = :mail AND u.eliminado = false";
            List<Usuario> resultado = em.createQuery(jpql, Usuario.class)
                    .setParameter("mail", mail)
                    .getResultList();
            return resultado.isEmpty() ? Optional.empty() : Optional.of(resultado.get(0));
        } finally {
            em.close();
        }
    }

    /**
     * Consulta JPQL: retorna los pedidos activos de un usuario.
     * Como la relación es unidireccional y Usuario es el dueño, se navega
     * desde Usuario hacia su colección u.pedidos mediante JOIN.
     * Se filtra por el id del usuario (:uid) y por p.eliminado = false
     * para excluir las bajas lógicas.
     */
    public List<Pedido> buscarPedidosPorUsuario(Long idUsuario) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT p FROM Usuario u JOIN u.pedidos p "
                    + "WHERE u.id = :uid AND p.eliminado = false";
            return em.createQuery(jpql, Pedido.class)
                    .setParameter("uid", idUsuario)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Consulta JPQL: obtiene el usuario dueño de un pedido.
     * Se navega desde Usuario hacia su colección de pedidos. No se filtra por
     * u.eliminado porque los pedidos de un usuario dado de baja deben seguir
     * mostrando el nombre del cliente en el historial.
     */
    public Optional<Usuario> buscarPorPedido(Long idPedido) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT u FROM Usuario u JOIN u.pedidos p WHERE p.id = :pid";
            List<Usuario> resultado = em.createQuery(jpql, Usuario.class)
                    .setParameter("pid", idPedido)
                    .getResultList();
            return resultado.isEmpty() ? Optional.empty() : Optional.of(resultado.get(0));
        } finally {
            em.close();
        }
    }
}
