package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.CategoriaProducto;
import com.water.sauce.sellPoint.domain.enums.TipoServicio;
import com.water.sauce.sellPoint.domain.exception.EstadoInvalidoException;
import com.water.sauce.sellPoint.domain.exception.MontoInsuficienteException;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoTest {

    private static final Clock RELOJ =
            Clock.fixed(Instant.parse("2026-10-11T18:00:00Z"), ZoneOffset.UTC);

    private final UUID cajeroId = UUID.randomUUID();

    private Producto hamburguesa() {
        return Producto.builder().codigo("101").nombre("Hamburguesa")
                .precio(Dinero.de("50")).categoria(CategoriaProducto.COCINA).build();
    }

    private Producto malteada() {
        return Producto.builder().codigo("201").nombre("Malteada")
                .precio(Dinero.de("30")).categoria(CategoriaProducto.BARRA).build();
    }

    private Pedido nuevo() {
        return Pedido.nuevo(cajeroId, RELOJ);
    }

    @Test
    @DisplayName("Un pedido nuevo nace sin cobrar, con la fecha del reloj y sin folio")
    void pruebaDePedidoNaceSinCobrarConFechaDelRelojYSinFolio() {
        Pedido pedido = nuevo();
        assertEquals(RELOJ.instant(), pedido.getFecha());
        assertEquals(cajeroId, pedido.getCreadoPorId());
        assertNull(pedido.getFolio());
        assertFalse(pedido.isCobrado());
        assertTrue(pedido.getItems().isEmpty());
        assertEquals(Dinero.CERO, pedido.calcularTotal());
    }

    @Test
    @DisplayName("El total suma los subtotales de todas las líneas")
    void pruebaDePedidoTotalSumaLosSubtotales() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 2, null);
        pedido.agregarItem(malteada(), 1, null);
        assertEquals(Dinero.de("130"), pedido.calcularTotal());
    }

    @Test
    @DisplayName("El mismo producto dos veces agrega otra línea")
    void pruebaDePedidoElMismoProductoDosVecesAgregaOtraLinea() {
        Producto producto = hamburguesa();
        Pedido pedido = nuevo();
        pedido.agregarItem(producto, 1, null);
        pedido.agregarItem(producto, 1, "sin tomate");
        assertEquals(2, pedido.getItems().size());
        assertEquals("sin tomate", pedido.getItems().get(1).getNota());
        assertEquals(Dinero.de("100"), pedido.calcularTotal());
    }

    @Test
    @DisplayName("No permite agregar productos inactivos")
    void pruebaDePedidoNoPermiteProductosInactivos() {
        Producto producto = hamburguesa();
        producto.desactivar();
        assertThrows(ValidacionException.class,
                () -> nuevo().agregarItem(producto, 1, null));
    }

    @Test
    @DisplayName("Cambia la cantidad de una línea conservando su nota")
    void pruebaDePedidoCambiaLaCantidadDeUnaLinea() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 1, "sin tomate");
        pedido.cambiarCantidad(0, 3);
        assertEquals(3, pedido.getItems().get(0).getCantidad());
        assertEquals("sin tomate", pedido.getItems().get(0).getNota());
        assertEquals(Dinero.de("150"), pedido.calcularTotal());
        assertThrows(ValidacionException.class, () -> pedido.cambiarCantidad(0, 0));
        assertThrows(ValidacionException.class, () -> pedido.cambiarCantidad(5, 2));
    }

    @Test
    @DisplayName("Quita una línea por su posición")
    void pruebaDePedidoQuitaUnaLineaPorPosicion() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 1, null);
        pedido.agregarItem(malteada(), 1, null);
        pedido.quitarItem(0);
        assertEquals(1, pedido.getItems().size());
        assertEquals("Malteada", pedido.getItems().get(0).getProducto().getNombre());
        assertThrows(ValidacionException.class, () -> pedido.quitarItem(5));
    }

    @Test
    @DisplayName("Cambiar el precio del producto no afecta al pedido")
    void pruebaDePedidoCambiarElPrecioDelProductoNoAfectaAlPedido() {
        Producto producto = hamburguesa();
        Pedido pedido = nuevo();
        pedido.agregarItem(producto, 1, null);
        producto.actualizar("Hamburguesa", Dinero.de("99"), CategoriaProducto.COCINA);
        assertEquals(Dinero.de("50"), pedido.calcularTotal());
    }

    @Test
    @DisplayName("Al cobrar calcula el cambio")
    void pruebaDePedidoCobrarCalculaElCambio() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 2, "sin mayonesa");
        pedido.cobrar(Dinero.de("200"));
        assertTrue(pedido.isCobrado());
        assertEquals(Dinero.de("200"), pedido.getMontoRecibido());
        assertEquals(Dinero.de("100"), pedido.getCambio());
    }

    @Test
    @DisplayName("Cobrar con el monto exacto deja el cambio en cero")
    void pruebaDePedidoCobrarConMontoExactoDejaCambioEnCero() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 1, null);
        pedido.cobrar(Dinero.de("50"));
        assertEquals(Dinero.CERO, pedido.getCambio());
    }

    @Test
    @DisplayName("Cobrar con monto menor o nulo lanza excepción y no cobra")
    void pruebaDePedidoCobrarConMontoMenorLanzaExcepcionYNoCobra() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 1, null);
        assertThrows(MontoInsuficienteException.class, () -> pedido.cobrar(Dinero.de("10")));
        assertThrows(ValidacionException.class, () -> pedido.cobrar(null));
        assertFalse(pedido.isCobrado());
        assertNull(pedido.getCambio());
    }

    @Test
    @DisplayName("No se cobra un pedido vacío")
    void pruebaDePedidoNoSeCobraUnPedidoVacio() {
        Pedido pedido = nuevo();
        assertThrows(EstadoInvalidoException.class, () -> pedido.cobrar(Dinero.de("100")));
    }

    @Test
    @DisplayName("Un pedido cobrado no admite cambios ni volver a cobrarse")
    void pruebaDePedidoUnPedidoCobradoEsInmutable() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 1, null);
        pedido.cobrar(Dinero.de("50"));
        assertThrows(EstadoInvalidoException.class, () -> pedido.agregarItem(malteada(), 1, null));
        assertThrows(EstadoInvalidoException.class, () -> pedido.quitarItem(0));
        assertThrows(EstadoInvalidoException.class, () -> pedido.cambiarCantidad(0, 2));
        assertThrows(EstadoInvalidoException.class, () -> pedido.cobrar(Dinero.de("50")));
    }

    @Test
    @DisplayName("getItems no permite modificar la lista")
    void pruebaDePedidoGetItemsNoPermiteModificarLaLista() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 1, null);
        assertThrows(UnsupportedOperationException.class, () -> pedido.getItems().clear());
    }

    @Test
    @DisplayName("El folio se asigna una sola vez y debe ser mayor a cero")
    void pruebaDePedidoAsignaElFolioUnaSolaVez() {
        Pedido pedido = nuevo();
        assertThrows(ValidacionException.class, () -> pedido.asignarFolio(0));
        pedido.asignarFolio(15);
        assertEquals(Long.valueOf(15), pedido.getFolio());
        assertThrows(EstadoInvalidoException.class, () -> pedido.asignarFolio(16));
    }

    @Test
    @DisplayName("Reconstruye un pedido cobrado desde persistencia")
    void pruebaDePedidoReconstruyeUnPedidoCobradoDesdePersistencia() {
        UUID id = UUID.randomUUID();
        ItemPedido item = ItemPedido.builder().producto(hamburguesa()).cantidad(2).build();
        Pedido pedido = Pedido.builder()
                .id(id).folio(7L).creadoPorId(cajeroId).fecha(RELOJ.instant())
                .items(List.of(item)).montoRecibido(Dinero.de("200")).build();
        assertEquals(id, pedido.getId());
        assertEquals(Long.valueOf(7), pedido.getFolio());
        assertTrue(pedido.isCobrado());
        assertEquals(Dinero.de("100"), pedido.getCambio());
        assertThrows(EstadoInvalidoException.class,
                () -> pedido.agregarItem(malteada(), 1, null));
    }

    @Test
    @DisplayName("Rechaza reconstruir un pedido con monto recibido menor al total")
    void pruebaDePedidoRechazaReconstruirConMontoMenorAlTotal() {
        ItemPedido item = ItemPedido.builder().producto(hamburguesa()).cantidad(2).build();
        assertThrows(ValidacionException.class, () -> Pedido.builder()
                .creadoPorId(cajeroId).fecha(RELOJ.instant())
                .items(List.of(item)).montoRecibido(Dinero.de("10")).build());
    }

    @Test
    @DisplayName("Creador, fecha y reloj son obligatorios; el folio debe ser positivo")
    void pruebaDePedidoCreadorFechaYRelojSonObligatorios() {
        assertThrows(ValidacionException.class, () -> Pedido.nuevo(null, RELOJ));
        assertThrows(ValidacionException.class, () -> Pedido.nuevo(cajeroId, null));
        assertThrows(ValidacionException.class,
                () -> Pedido.builder().creadoPorId(cajeroId).build());
        assertThrows(ValidacionException.class,
                () -> Pedido.builder().creadoPorId(cajeroId).fecha(RELOJ.instant()).folio(0L).build());
    }

    @Test
    @DisplayName("La igualdad es por ID")
    void pruebaDePedidoLaIgualdadEsPorId() {
        UUID id = UUID.randomUUID();
        Pedido a = Pedido.builder().id(id).creadoPorId(cajeroId).fecha(RELOJ.instant()).build();
        Pedido b = Pedido.builder().id(id).creadoPorId(UUID.randomUUID())
                .fecha(RELOJ.instant()).build();
        assertEquals(a, b);
        assertNotEquals(a, nuevo());
    }

    @Test
    @DisplayName("Por defecto es para comer ahí y se puede cambiar a para llevar antes de cobrar")
    void pruebaDePedidoTipoDeServicioPorDefectoYCambio() {
        Pedido pedido = nuevo();
        assertEquals(TipoServicio.COMER_AQUI, pedido.getTipoServicio());
        pedido.cambiarTipoServicio(TipoServicio.PARA_LLEVAR);
        assertEquals(TipoServicio.PARA_LLEVAR, pedido.getTipoServicio());
        assertThrows(ValidacionException.class, () -> pedido.cambiarTipoServicio(null));
    }

    @Test
    @DisplayName("Un pedido cobrado no puede cambiar su tipo de servicio")
    void pruebaDePedidoCobradoNoCambiaElTipoDeServicio() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 1, null);
        pedido.cobrar(Dinero.de("50"));
        assertThrows(EstadoInvalidoException.class,
                () -> pedido.cambiarTipoServicio(TipoServicio.PARA_LLEVAR));
    }

    @Test
    @DisplayName("Reconstruye el tipo de servicio desde persistencia")
    void pruebaDePedidoReconstruyeElTipoDeServicio() {
        Pedido pedido = Pedido.builder().creadoPorId(cajeroId).fecha(RELOJ.instant())
                .tipoServicio(TipoServicio.PARA_LLEVAR).build();
        assertEquals(TipoServicio.PARA_LLEVAR, pedido.getTipoServicio());
    }

    @Test
    @DisplayName("Rechaza reconstruir un pedido cobrado sin productos")
    void pruebaDePedidoRechazaReconstruirCobradoSinProductos() {
        assertThrows(ValidacionException.class, () -> Pedido.builder()
                .creadoPorId(cajeroId).fecha(RELOJ.instant())
                .montoRecibido(Dinero.de("10")).build());
    }
    @Test
    @DisplayName("Rechaza productos nulos y posiciones negativas")
    void pruebaDePedidoRechazaProductoNuloYPosicionesNegativas() {
        Pedido pedido = nuevo();
        pedido.agregarItem(hamburguesa(), 1, null);
        assertThrows(ValidacionException.class, () -> pedido.agregarItem(null, 1, null));
        assertThrows(ValidacionException.class, () -> pedido.quitarItem(-1));
        assertThrows(ValidacionException.class, () -> pedido.cambiarCantidad(-1, 2));
    }
}