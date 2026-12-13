package com.water.sauce.sellPoint.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
public class ItemPedido {
    private final Producto producto;
    private final Dinero precioUnitario;
    private final int cantidad;
    private final String nota;

    @Builder
    private ItemPedido(Producto producto, Dinero precioUnitario, int cantidad, String nota) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        this.producto = producto;
        this.precioUnitario = precioUnitario != null ? precioUnitario : producto.getPrecio();
        this.cantidad = cantidad;
        this.nota = nota;
    }

    public ItemPedido conCantidad(int nuevaCantidad) {
        return ItemPedido.builder()
                .producto(producto)
                .precioUnitario(precioUnitario)
                .cantidad(nuevaCantidad)
                .nota(nota)
                .build();
    }

    public Dinero getSubtotal() {
        return precioUnitario.por(cantidad);
    }
}