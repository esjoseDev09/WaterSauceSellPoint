package com.water.sauce.sellPoint.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoTest {

    private final Usuario cajero = new Usuario("Ana", "ana", "hash", Rol.EMPLEADO_NIVEL_2);
    private final Usuario otroCajero = new Usuario("Luis", "luis", "hash", Rol.EMPLEADO_NIVEL_2);
    private final Usuario encargado = new Usuario("Eva", "eva", "hash", Rol.EMPLEADO_NIVEL_1);

    private Producto hamburguesa() {
        return new Producto("101", "Hamburguesa", new BigDecimal("50"), CategoriaProducto.COCINA);
    }

    private Producto malteada() {
        return new Producto("201", "Malteada", new BigDecimal("30"), CategoriaProducto.BARRA);
    }

    @Test
    @DisplayName("Debe sumar correctamente los subtotales de todos los items")
    void pruebaDePedidoTotalSumaLosSubtotales() {
        Pedido pedido = new Pedido(cajero.getId());
        pedido.agregarItem(hamburguesa(), 2, null);
        pedido.agregarItem(malteada(), 1, null);
        assertEquals(0, new BigDecimal("130").compareTo(pedido.calcularTotal()));
    }

    @Test
    @DisplayName("Al cobrar debe calcular correctamente el cambio")
    void pruebaDePedidoCobrarCalculaElCambio() {
        Pedido pedido = new Pedido(cajero.getId());
        pedido.agregarItem(hamburguesa(), 2, "sin mayonesa");
        pedido.cobrar(new BigDecimal("200"));
        assertEquals(0, new BigDecimal("100").compareTo(pedido.getCambio()));
    }

    @Test
    @DisplayName("Cobrar con monto menor al total debe lanzar excepción")
    void pruebaDePedidoCobrarConMontoMenorLanzaExcepcion() {
        Pedido pedido = new Pedido(cajero.getId());
        pedido.agregarItem(hamburguesa(), 1, null);
        assertThrows(IllegalArgumentException.class,
                () -> pedido.cobrar(new BigDecimal("10")));
    }

    @Test
    @DisplayName("Cambiar el precio del producto no debe afectar pedidos existentes")
    void pruebaDePedidoCambiarPrecioDelProductoNoAfectaPedidosExistentes() {
        Producto producto = hamburguesa();
        Pedido pedido = new Pedido(cajero.getId());
        pedido.agregarItem(producto, 1, null);
        producto.actualizar("Hamburguesa", new BigDecimal("99"), CategoriaProducto.COCINA);
        assertEquals(0, new BigDecimal("50").compareTo(pedido.calcularTotal()));
    }

    @Test
    @DisplayName("Empleado nivel 2 solo puede cancelar sus propios pedidos")
    void pruebaDePedidoNivel2SoloCancelaSusPropiosPedidos() {
        Pedido pedido = new Pedido(cajero.getId());
        assertTrue(pedido.puedeSerCanceladoPor(cajero));
        assertFalse(pedido.puedeSerCanceladoPor(otroCajero));
    }

    @Test
    @DisplayName("Empleado nivel 1 puede cancelar cualquier pedido")
    void pruebaDePedidoNivel1CancelaCualquierPedido() {
        Pedido pedido = new Pedido(cajero.getId());
        assertTrue(pedido.puedeSerCanceladoPor(encargado));
    }
}
