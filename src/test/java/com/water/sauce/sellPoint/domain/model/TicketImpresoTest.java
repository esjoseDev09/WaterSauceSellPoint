package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.TipoServicio;
import com.water.sauce.sellPoint.domain.enums.TipoTicket;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketImpresoTest {

    private static final Instant FECHA = Instant.parse("2026-10-11T18:00:00Z");

    private LineaTicket lineaSinPrecio() {
        return new LineaTicket("Hamburguesa", 1, null, null, null);
    }

    private LineaTicket lineaConPrecio() {
        return new LineaTicket("Hamburguesa", 1, null, Dinero.de("50"), Dinero.de("50"));
    }

    @Test
    @DisplayName("Un ticket de cliente válido conserva sus datos")
    void pruebaDeTicketImpresoClienteValidoConservaSusDatos() {
        TicketImpreso ticket = new TicketImpreso(TipoTicket.CLIENTE, 5, FECHA,
                TipoServicio.PARA_LLEVAR, List.of(lineaConPrecio()),
                Dinero.de("50"), Dinero.de("100"), Dinero.de("50"));
        assertEquals(TipoTicket.CLIENTE, ticket.tipo());
        assertEquals(5L, ticket.folio());
        assertEquals(FECHA, ticket.fecha());
        assertEquals(TipoServicio.PARA_LLEVAR, ticket.tipoServicio());
        assertEquals(Dinero.de("50"), ticket.total());
        assertEquals(Dinero.de("100"), ticket.montoRecibido());
        assertEquals(Dinero.de("50"), ticket.cambio());
    }

    @Test
    @DisplayName("El ticket de cliente exige total, monto recibido y cambio")
    void pruebaDeTicketImpresoClienteExigeTotales() {
        List<LineaTicket> lineas = List.of(lineaConPrecio());
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.CLIENTE, 5, FECHA, TipoServicio.COMER_AQUI, lineas,
                null, Dinero.de("100"), Dinero.de("50")));
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.CLIENTE, 5, FECHA, TipoServicio.COMER_AQUI, lineas,
                Dinero.de("50"), null, Dinero.de("50")));
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.CLIENTE, 5, FECHA, TipoServicio.COMER_AQUI, lineas,
                Dinero.de("50"), Dinero.de("100"), null));
    }

    @Test
    @DisplayName("Los tickets de cocina y barra no llevan totales")
    void pruebaDeTicketImpresoCocinaYBarraNoLlevanTotales() {
        List<LineaTicket> lineas = List.of(lineaSinPrecio());
        TicketImpreso cocina = new TicketImpreso(TipoTicket.COCINA, 5, FECHA,
                TipoServicio.COMER_AQUI, lineas, null, null, null);
        assertEquals(TipoTicket.COCINA, cocina.tipo());
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.BARRA, 5, FECHA, TipoServicio.COMER_AQUI, lineas,
                Dinero.de("50"), null, null));
    }

    @Test
    @DisplayName("Tipo, folio, fecha, tipo de servicio y líneas son obligatorios")
    void pruebaDeTicketImpresoCamposObligatorios() {
        List<LineaTicket> lineas = List.of(lineaSinPrecio());
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                null, 5, FECHA, TipoServicio.COMER_AQUI, lineas, null, null, null));
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.COCINA, 0, FECHA, TipoServicio.COMER_AQUI, lineas,
                null, null, null));
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.COCINA, 5, null, TipoServicio.COMER_AQUI, lineas,
                null, null, null));
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.COCINA, 5, FECHA, null, lineas, null, null, null));
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.COCINA, 5, FECHA, TipoServicio.COMER_AQUI, null,
                null, null, null));
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.COCINA, 5, FECHA, TipoServicio.COMER_AQUI, List.of(),
                null, null, null));
    }

    @Test
    @DisplayName("Las líneas del ticket no se pueden modificar desde afuera")
    void pruebaDeTicketImpresoLasLineasSonInmutables() {
        List<LineaTicket> origen = new ArrayList<>(List.of(lineaSinPrecio()));
        TicketImpreso ticket = new TicketImpreso(TipoTicket.COCINA, 5, FECHA,
                TipoServicio.COMER_AQUI, origen, null, null, null);
        origen.add(lineaSinPrecio());
        assertEquals(1, ticket.lineas().size());
        assertThrows(UnsupportedOperationException.class,
                () -> ticket.lineas().add(lineaSinPrecio()));
    }
    @Test
    @DisplayName("Cocina y barra rechazan monto recibido o cambio aunque no lleven total")
    void pruebaDeTicketImpresoCocinaYBarraRechazanMontoOCambioSueltos() {
        List<LineaTicket> lineas = List.of(lineaSinPrecio());
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.COCINA, 5, FECHA, TipoServicio.COMER_AQUI, lineas,
                null, Dinero.de("100"), null));
        assertThrows(ValidacionException.class, () -> new TicketImpreso(
                TipoTicket.BARRA, 5, FECHA, TipoServicio.COMER_AQUI, lineas,
                null, null, Dinero.de("50")));
    }
}