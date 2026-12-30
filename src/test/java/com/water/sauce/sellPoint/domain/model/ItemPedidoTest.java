package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.CategoriaProducto;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ItemPedidoTest {

    private Producto hamburguesa() {
        return Producto.builder()
                .codigo("101")
                .nombre("Hamburguesa")
                .precio(Dinero.de("50"))
                .categoria(CategoriaProducto.COCINA)
                .build();
    }

    @Test
    @DisplayName("El subtotal es el precio unitario por la cantidad")
    void pruebaDeItemPedidoSubtotalEsPrecioUnitarioPorCantidad() {
        ItemPedido item = ItemPedido.builder().producto(hamburguesa()).cantidad(3).build();
        assertEquals(Dinero.de("50"), item.getPrecioUnitario());
        assertEquals(Dinero.de("150"), item.getSubtotal());
    }

    @Test
    @DisplayName("Guarda el precio del momento de la venta aunque el producto cambie")
    void pruebaDeItemPedidoGuardaElPrecioDelMomentoDeLaVenta() {
        Producto producto = hamburguesa();
        ItemPedido item = ItemPedido.builder().producto(producto).cantidad(1).build();
        producto.actualizar("Hamburguesa", Dinero.de("99"), CategoriaProducto.COCINA);
        assertEquals(Dinero.de("50"), item.getPrecioUnitario());
    }

    @Test
    @DisplayName("Conservar el precio original al cambiar la cantidad")
    void pruebaDeItemPedidoConCantidadConservaElPrecioOriginal() {
        Producto producto = hamburguesa();
        ItemPedido item = ItemPedido.builder().producto(producto).cantidad(1).nota("sin tomate").build();
        producto.actualizar("Hamburguesa", Dinero.de("99"), CategoriaProducto.COCINA);
        ItemPedido modificado = item.conCantidad(2);
        assertEquals(Dinero.de("50"), modificado.getPrecioUnitario());
        assertEquals(Dinero.de("100"), modificado.getSubtotal());
        assertEquals("sin tomate", modificado.getNota());
        assertEquals(1, item.getCantidad());
    }

    @Test
    @DisplayName("La cantidad debe ser mayor a cero")
    void pruebaDeItemPedidoCantidadDebeSerMayorACero() {
        assertThrows(ValidacionException.class,
                () -> ItemPedido.builder().producto(hamburguesa()).cantidad(0).build());
        assertThrows(ValidacionException.class,
                () -> ItemPedido.builder().producto(hamburguesa()).cantidad(-2).build());
    }

    @Test
    @DisplayName("El producto es obligatorio")
    void pruebaDeItemPedidoProductoEsObligatorio() {
        assertThrows(ValidacionException.class,
                () -> ItemPedido.builder().cantidad(1).build());
    }

    @Test
    @DisplayName("La nota es opcional")
    void pruebaDeItemPedidoLaNotaEsOpcional() {
        ItemPedido sinNota = ItemPedido.builder().producto(hamburguesa()).cantidad(1).build();
        ItemPedido conNota = ItemPedido.builder().producto(hamburguesa()).cantidad(1)
                .nota("sin mayonesa").build();
        assertNull(sinNota.getNota());
        assertEquals("sin mayonesa", conNota.getNota());
    }
}