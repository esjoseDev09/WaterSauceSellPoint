package com.water.sauce.sellPoint.domain.service;

import com.water.sauce.sellPoint.domain.enums.CategoriaProducto;
import com.water.sauce.sellPoint.domain.enums.TipoServicio;
import com.water.sauce.sellPoint.domain.enums.TipoTicket;
import com.water.sauce.sellPoint.domain.exception.EstadoInvalidoException;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import com.water.sauce.sellPoint.domain.model.Dinero;
import com.water.sauce.sellPoint.domain.model.LineaTicket;
import com.water.sauce.sellPoint.domain.model.Pedido;
import com.water.sauce.sellPoint.domain.model.Producto;
import com.water.sauce.sellPoint.domain.model.TicketImpreso;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GeneradorTicketsTest {

    private static final Clock RELOJ =
            Clock.fixed(Instant.parse("2026-10-11T18:00:00Z"), ZoneOffset.UTC);

    private final GeneradorTickets generador = new GeneradorTickets();

    private Producto producto(String codigo, String nombre, String precio,
                              CategoriaProducto categoria) {
        return Producto.builder().codigo(codigo).nombre(nombre)
                .precio(Dinero.de(precio)).categoria(categoria).build();
    }

    private Producto hamburguesa() {
        return producto("101", "Hamburguesa", "50", CategoriaProducto.COCINA);
    }

    private Producto malteada() {
        return producto("201", "Malteada", "30", CategoriaProducto.BARRA);
    }

    private Pedido nuevoPedido() {
        return Pedido.nuevo(UUID.randomUUID(), RELOJ);
    }

    private Pedido cobrarConFolio(Pedido pedido, String monto) {
        pedido.cobrar(Dinero.de(monto));
        pedido.asignarFolio(23);
        return pedido;
    }

    private List<TipoTicket> tipos(List<TicketImpreso> tickets) {
        return tickets.stream().map(TicketImpreso::tipo).toList();
    }

    private TicketImpreso ticketDe(List<TicketImpreso> tickets, TipoTicket tipo) {
        return tickets.stream().filter(t -> t.tipo() == tipo).findFirst().orElseThrow();
    }

    @Test
    @DisplayName("Un pedido solo de cocina genera ticket de cliente y de cocina")
    void pruebaDeGeneradorTicketsSoloCocinaGeneraClienteYCocina() {
        Pedido pedido = nuevoPedido();
        pedido.agregarItem(hamburguesa(), 1, null);
        List<TicketImpreso> tickets = generador.generar(cobrarConFolio(pedido, "100"));
        assertEquals(List.of(TipoTicket.CLIENTE, TipoTicket.COCINA), tipos(tickets));
    }

    @Test
    @DisplayName("Un pedido solo de barra genera ticket de cliente y de barra")
    void pruebaDeGeneradorTicketsSoloBarraGeneraClienteYBarra() {
        Pedido pedido = nuevoPedido();
        pedido.agregarItem(malteada(), 1, null);
        List<TicketImpreso> tickets = generador.generar(cobrarConFolio(pedido, "100"));
        assertEquals(List.of(TipoTicket.CLIENTE, TipoTicket.BARRA), tipos(tickets));
    }

    @Test
    @DisplayName("Un pedido mixto genera los tres tickets en orden cliente, cocina, barra")
    void pruebaDeGeneradorTicketsMixtoGeneraLosTresTickets() {
        Pedido pedido = nuevoPedido();
        pedido.agregarItem(hamburguesa(), 1, null);
        pedido.agregarItem(malteada(), 1, null);
        List<TicketImpreso> tickets = generador.generar(cobrarConFolio(pedido, "100"));
        assertEquals(List.of(TipoTicket.CLIENTE, TipoTicket.COCINA, TipoTicket.BARRA),
                tipos(tickets));
    }

    @Test
    @DisplayName("Todos los tickets comparten el folio y la fecha del pedido")
    void pruebaDeGeneradorTicketsComparteFolioYFecha() {
        Pedido pedido = nuevoPedido();
        pedido.agregarItem(hamburguesa(), 1, null);
        pedido.agregarItem(malteada(), 1, null);
        List<TicketImpreso> tickets = generador.generar(cobrarConFolio(pedido, "100"));
        for (TicketImpreso ticket : tickets) {
            assertEquals(23L, ticket.folio());
            assertEquals(RELOJ.instant(), ticket.fecha());
        }
    }

    @Test
    @DisplayName("El ticket de cliente lleva todas las líneas con precios, total, monto y cambio")
    void pruebaDeGeneradorTicketsClienteLlevaPreciosYTotales() {
        Pedido pedido = nuevoPedido();
        pedido.agregarItem(hamburguesa(), 2, "sin mayonesa");
        pedido.agregarItem(malteada(), 1, null);
        TicketImpreso cliente = ticketDe(
                generador.generar(cobrarConFolio(pedido, "200")), TipoTicket.CLIENTE);

        assertEquals(2, cliente.lineas().size());
        LineaTicket primera = cliente.lineas().get(0);
        assertEquals("Hamburguesa", primera.nombre());
        assertEquals(2, primera.cantidad());
        assertEquals("sin mayonesa", primera.nota());
        assertEquals(Dinero.de("50"), primera.precioUnitario());
        assertEquals(Dinero.de("100"), primera.subtotal());
        assertEquals(Dinero.de("130"), cliente.total());
        assertEquals(Dinero.de("200"), cliente.montoRecibido());
        assertEquals(Dinero.de("70"), cliente.cambio());
    }

    @Test
    @DisplayName("Los tickets de cocina y barra solo llevan sus productos y sin precios")
    void pruebaDeGeneradorTicketsCocinaYBarraLlevanSoloSusProductosSinPrecios() {
        Pedido pedido = nuevoPedido();
        pedido.agregarItem(hamburguesa(), 2, "sin mayonesa");
        pedido.agregarItem(malteada(), 1, null);
        List<TicketImpreso> tickets = generador.generar(cobrarConFolio(pedido, "200"));

        TicketImpreso cocina = ticketDe(tickets, TipoTicket.COCINA);
        assertEquals(1, cocina.lineas().size());
        assertEquals("Hamburguesa", cocina.lineas().get(0).nombre());
        assertEquals(2, cocina.lineas().get(0).cantidad());
        assertEquals("sin mayonesa", cocina.lineas().get(0).nota());
        assertNull(cocina.lineas().get(0).precioUnitario());
        assertNull(cocina.lineas().get(0).subtotal());
        assertNull(cocina.total());

        TicketImpreso barra = ticketDe(tickets, TipoTicket.BARRA);
        assertEquals(1, barra.lineas().size());
        assertEquals("Malteada", barra.lineas().get(0).nombre());
        assertNull(barra.cambio());
    }

    @Test
    @DisplayName("El mismo producto con notas distintas aparece como dos líneas en cocina")
    void pruebaDeGeneradorTicketsMismoProductoConNotasDistintasSonDosLineas() {
        Producto producto = hamburguesa();
        Pedido pedido = nuevoPedido();
        pedido.agregarItem(producto, 1, null);
        pedido.agregarItem(producto, 1, "sin tomate");
        TicketImpreso cocina = ticketDe(
                generador.generar(cobrarConFolio(pedido, "100")), TipoTicket.COCINA);
        assertEquals(2, cocina.lineas().size());
        assertNull(cocina.lineas().get(0).nota());
        assertEquals("sin tomate", cocina.lineas().get(1).nota());
    }

    @Test
    @DisplayName("Por defecto los tickets son para comer ahí")
    void pruebaDeGeneradorTicketsPorDefectoSonParaComerAhi() {
        Pedido pedido = nuevoPedido();
        pedido.agregarItem(hamburguesa(), 1, null);
        for (TicketImpreso ticket : generador.generar(cobrarConFolio(pedido, "100"))) {
            assertEquals(TipoServicio.COMER_AQUI, ticket.tipoServicio());
        }
    }

    @Test
    @DisplayName("Los tres tickets heredan el tipo de servicio para llevar")
    void pruebaDeGeneradorTicketsHeredanElTipoParaLlevar() {
        Pedido pedido = nuevoPedido();
        pedido.agregarItem(hamburguesa(), 1, null);
        pedido.agregarItem(malteada(), 1, null);
        pedido.cambiarTipoServicio(TipoServicio.PARA_LLEVAR);
        for (TicketImpreso ticket : generador.generar(cobrarConFolio(pedido, "100"))) {
            assertEquals(TipoServicio.PARA_LLEVAR, ticket.tipoServicio());
        }
    }

    @Test
    @DisplayName("No genera tickets de un pedido sin cobrar, sin folio o nulo")
    void pruebaDeGeneradorTicketsRechazaPedidosNoListos() {
        Pedido sinCobrar = nuevoPedido();
        sinCobrar.agregarItem(hamburguesa(), 1, null);
        assertThrows(EstadoInvalidoException.class, () -> generador.generar(sinCobrar));

        Pedido sinFolio = nuevoPedido();
        sinFolio.agregarItem(hamburguesa(), 1, null);
        sinFolio.cobrar(Dinero.de("100"));
        assertThrows(EstadoInvalidoException.class, () -> generador.generar(sinFolio));

        assertThrows(ValidacionException.class, () -> generador.generar(null));
    }

    @Test
    @DisplayName("Reproduce el pedido real de la referencia 043724")
    void pruebaDeGeneradorTicketsReproduceElPedidoRealDeLaReferencia043724() {
        Clock reloj = Clock.fixed(Instant.parse("2026-12-12T16:19:02Z"), ZoneOffset.UTC);
        Pedido pedido = Pedido.nuevo(UUID.randomUUID(), reloj);
        pedido.agregarItem(producto("102", "Hamburguesa sencilla c/papas", "135",
                CategoriaProducto.COCINA), 1, null);
        pedido.agregarItem(producto("101", "Hamburguesa sencilla", "100",
                CategoriaProducto.COCINA), 2, null);
        pedido.agregarItem(producto("201", "Malteada grande", "80",
                CategoriaProducto.BARRA), 1, null);
        pedido.agregarItem(producto("301", "Coca c/hielo", "20",
                CategoriaProducto.BARRA), 1, null);
        pedido.cobrar(Dinero.de("500"));
        pedido.asignarFolio(43724);

        List<TicketImpreso> tickets = generador.generar(pedido);

        assertEquals(List.of(TipoTicket.CLIENTE, TipoTicket.COCINA, TipoTicket.BARRA),
                tipos(tickets));
        TicketImpreso cliente = ticketDe(tickets, TipoTicket.CLIENTE);
        assertEquals(Dinero.de("435"), cliente.total());
        assertEquals(Dinero.de("65"), cliente.cambio());
        assertEquals(Dinero.de("200"), cliente.lineas().get(1).subtotal());

        TicketImpreso cocina = ticketDe(tickets, TipoTicket.COCINA);
        assertEquals(2, cocina.lineas().size());
        assertEquals(2, cocina.lineas().get(1).cantidad());
        assertEquals("Hamburguesa sencilla", cocina.lineas().get(1).nombre());

        TicketImpreso barra = ticketDe(tickets, TipoTicket.BARRA);
        assertEquals(List.of("Malteada grande", "Coca c/hielo"),
                barra.lineas().stream().map(LineaTicket::nombre).toList());
        assertEquals(43724L, barra.folio());
    }
}