package com.tp.jpa.model.dto;

/**
 * Representa un producto y su cantidad en la lista temporal que arma el
 * operador antes de confirmar el alta de un pedido. Solo guarda el ID del
 * producto, nunca una entidad asociada a otro EntityManager.
 */
public record ItemPedido(Long idProducto, int cantidad) {
}
