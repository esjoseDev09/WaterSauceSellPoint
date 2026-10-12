package com.water.sauce.sellPoint.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoTest {

    private final Usuario cajero = Usuario.builder().nombre("Ana").username("ana").passwordHash("hash").rol(Rol.EMPLEADO_NIVEL_2).build();
    private final Usuario otroCajero = Usuario.builder().nombre("Luis").username("luis").passwordHash("hash").rol(Rol.EMPLEADO_NIVEL_2).build();
    private final Usuario encargado = Usuario.builder().nombre("Eva").username("eva").passwordHash("hash").rol(Rol.EMPLEADO_NIVEL_1).build();

    private Producto hamburguesa() {
        return Producto.builder()
                .codigo("101")
                .nombre("Hamburguesa")
                .precio(Dinero.de("50"))
                .categoria(CategoriaProducto.COCINA)
                .build();
    }

    private Producto malteada() {
        return Producto.builder()
                .codigo("201")
                .nombre("Malteada")
                .precio(Dinero.de("30"))
                .categoria(CategoriaProducto.BARRA)
                .build();
    }

    @Test
    @DisplayName("Debe sumar correctamente los subtotales de todos los items")
    void pruebaDePedidoTotalSumaLosSubtotales() {
        Pedido pedido = new Pedido(cajero.getId());
        pedido.agregarItem(hamburguesa(), 2, null);
        pedido.agregarItem(malteada(), 1, null);
        assertEquals(Dinero.de("130"), pedido.calcularTotal());
    }

    @Test
    @DisplayName("Al cobrar debe calcular correctamente el cambio")
    void pruebaDePedidoCobrarCalculaElCambio() {
        Pedido pedido = new Pedido(cajero.getId());
        pedido.agregarItem(hamburguesa(), 2, "sin mayonesa");
        pedido.cobrar(Dinero.de("200"));
        assertEquals(Dinero.de("100"), pedido.getCambio());
    }

    @Test
    @DisplayName("Cobrar con monto menor al total debe lanzar excepción")
    void pruebaDePedidoCobrarConMontoMenorLanzaExcepcion() {
        Pedido pedido = new Pedido(cajero.getId());
        pedido.agregarItem(hamburguesa(), 1, null);
        assertThrows(IllegalArgumentException.class,
                () -> pedido.cobrar(Dinero.de("10")));
    }

    @Test
    @DisplayName("Cambiar el precio del producto no debe afectar pedidos existentes")
    void pruebaDePedidoCambiarPrecioDelProductoNoAfectaPedidosExistentes() {
        Producto producto = hamburguesa();
        Pedido pedido = new Pedido(cajero.getId());
        pedido.agregarItem(producto, 1, null);
        producto.actualizar("Hamburguesa", Dinero.de("99"), CategoriaProducto.COCINA);
        assertEquals(Dinero.de("50"), pedido.calcularTotal());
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
