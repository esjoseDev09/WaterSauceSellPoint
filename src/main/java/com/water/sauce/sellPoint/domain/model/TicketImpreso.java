//TODO: Terminar esta clase despues, pendientes de agregar: TipoTicket.java, GeneradorTickets.java
package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.TipoServicio;
import com.water.sauce.sellPoint.domain.enums.TipoTicket;

import java.time.Instant;
import java.util.List;

public record TicketImpreso(TipoTicket tipo, long folio, Instant fecha,
                            TipoServicio tipoServicio, List<LineaTicket> lineas,
                            Dinero total, Dinero montoRecibido, Dinero cambio) {

    public TicketImpreso {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de ticket es obligatorio");
        }
        if (folio <= 0) {
            throw new IllegalArgumentException("El folio debe ser mayor a cero");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }
        if (tipoServicio == null) {
            throw new IllegalArgumentException("El tipo de servicio es obligatorio");
        }
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("El ticket debe tener al menos una línea");
        }
        boolean llevaTotales = total != null && montoRecibido != null && cambio != null;
        boolean sinTotales = total == null && montoRecibido == null && cambio == null;
        if (tipo == TipoTicket.CLIENTE && !llevaTotales) {
            throw new IllegalArgumentException(
                    "El ticket de cliente requiere total, monto recibido y cambio");
        }
        if (tipo != TipoTicket.CLIENTE && !sinTotales) {
            throw new IllegalArgumentException(
                    "Los tickets de cocina y barra no llevan totales");
        }
        lineas = List.copyOf(lineas);
    }
}
