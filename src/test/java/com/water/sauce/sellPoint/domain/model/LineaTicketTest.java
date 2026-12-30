package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LineaTicketTest {

    @Test
    @DisplayName("Una línea de cliente conserva nombre, cantidad, nota, precio y subtotal")
    void pruebaDeLineaTicketConPrecioConservaSusDatos() {
        LineaTicket linea = new LineaTicket("Hamburguesa", 2, "sin mayonesa",
                Dinero.de("50"), Dinero.de("100"));
        assertEquals("Hamburguesa", linea.nombre());
        assertEquals(2, linea.cantidad());
        assertEquals("sin mayonesa", linea.nota());
        assertEquals(Dinero.de("50"), linea.precioUnitario());
        assertEquals(Dinero.de("100"), linea.subtotal());
    }

    @Test
    @DisplayName("Una línea de cocina o barra puede ir sin precios ni nota")
    void pruebaDeLineaTicketSinPrecioNiNotaEsValida() {
        LineaTicket linea = new LineaTicket("Malteada", 1, null, null, null);
        assertNull(linea.nota());
        assertNull(linea.precioUnitario());
        assertNull(linea.subtotal());
    }

    @Test
    @DisplayName("El nombre es obligatorio")
    void pruebaDeLineaTicketNombreEsObligatorio() {
        assertThrows(ValidacionException.class,
                () -> new LineaTicket(null, 1, null, null, null));
        assertThrows(ValidacionException.class,
                () -> new LineaTicket(" ", 1, null, null, null));
    }

    @Test
    @DisplayName("La cantidad debe ser mayor a cero")
    void pruebaDeLineaTicketCantidadDebeSerMayorACero() {
        assertThrows(ValidacionException.class,
                () -> new LineaTicket("Hamburguesa", 0, null, null, null));
        assertThrows(ValidacionException.class,
                () -> new LineaTicket("Hamburguesa", -1, null, null, null));
    }

    @Test
    @DisplayName("El precio unitario y el subtotal van juntos o ninguno")
    void pruebaDeLineaTicketPrecioYSubtotalVanJuntos() {
        assertThrows(ValidacionException.class,
                () -> new LineaTicket("Hamburguesa", 1, null, Dinero.de("50"), null));
        assertThrows(ValidacionException.class,
                () -> new LineaTicket("Hamburguesa", 1, null, null, Dinero.de("50")));
    }
}