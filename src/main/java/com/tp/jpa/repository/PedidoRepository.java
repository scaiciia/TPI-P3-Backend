package com.tp.jpa.repository;

import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.Producto;
import com.tp.jpa.model.Usuario;
import com.tp.jpa.model.dto.ItemPedido;
import com.tp.jpa.model.enums.Estado;
import com.tp.jpa.model.enums.FormaPago;
import com.tp.jpa.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDate;
import java.util.List;

public class PedidoRepository extends BaseRepository<Pedido> {

    public PedidoRepository() {
        super(Pedido.class);
    }

    /**
     * Consulta JPQL: retorna todos los pedidos activos con un estado específico.
     * Útil para filtrar PENDIENTE, CONFIRMADO, TERMINADO o CANCELADO.
     * Se filtra por el parámetro nombrado :estado y por p.eliminado = false.
     */
    public List<Pedido> buscarPorEstado(Estado estado) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT p FROM Pedido p WHERE p.estado = :estado AND p.eliminado = false";
            return em.createQuery(jpql, Pedido.class)
                    .setParameter("estado", estado)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Consulta JPQL: retorna los pedidos activos de un usuario.
     * Se navega desde Usuario hacia su colección u.pedidos (relación
     * unidireccional), filtrando por :uid y por p.eliminado = false.
     */
    public List<Pedido> buscarPorUsuario(Long idUsuario) {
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
     * Alta de un pedido completo dentro de UNA única transacción atómica.
     * Recibe solo IDs de producto y cantidades (lista temporal), recupera las
     * entidades gestionadas con em.find(), valida disponibilidad y stock,
     * calcula subtotales y total, reduce el inventario y persiste el pedido
     * junto con sus detalles por cascade. Ante cualquier error hace rollback.
     */
    public Pedido registrarPedido(Long idUsuario, FormaPago formaPago, List<ItemPedido> items) {
        if (idUsuario == null) {
            throw new IllegalArgumentException("Debe seleccionar un usuario.");
        }
        if (formaPago == null) {
            throw new IllegalArgumentException("Debe seleccionar una forma de pago.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un detalle.");
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Usuario usuario = em.find(Usuario.class, idUsuario);
            if (usuario == null || usuario.isEliminado()) {
                throw new IllegalArgumentException("El usuario seleccionado no existe o está dado de baja.");
            }

            Pedido pedido = new Pedido();
            pedido.setFecha(LocalDate.now());
            pedido.setEstado(Estado.PENDIENTE);
            pedido.setFormaPago(formaPago);

            for (ItemPedido item : items) {
                if (item == null || item.idProducto() == null || item.cantidad() <= 0) {
                    throw new IllegalArgumentException("Hay un ítem inválido en el pedido.");
                }

                Producto producto = em.find(Producto.class, item.idProducto());
                if (producto == null || producto.isEliminado()) {
                    throw new IllegalArgumentException("El producto con ID " + item.idProducto()
                            + " no existe o está dado de baja.");
                }
                if (!Boolean.TRUE.equals(producto.getDisponible())) {
                    throw new IllegalArgumentException("El producto \"" + producto.getNombre()
                            + "\" no está disponible.");
                }
                if (producto.getStock() < item.cantidad()) {
                    throw new IllegalArgumentException("Stock insuficiente de \"" + producto.getNombre()
                            + "\". Disponible: " + producto.getStock()
                            + ", solicitado: " + item.cantidad() + ".");
                }

                pedido.addDetallePedido(item.cantidad(), producto);
                producto.setStock(producto.getStock() - item.cantidad());
            }

            if (pedido.getDetalles().isEmpty()) {
                throw new IllegalArgumentException("El pedido debe tener al menos un detalle.");
            }

            pedido.calcularTotal();

            // Usuario es la dueña de la relación: al agregar el pedido a su
            // colección se completa la FK usuario_id en la tabla pedido.
            usuario.addPedido(pedido);
            em.persist(pedido);

            tx.commit();
            return pedido;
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
