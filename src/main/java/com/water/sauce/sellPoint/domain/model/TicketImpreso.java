//TODO: Terminar esta clase despues, pendientes de agregar: TipoTicket.java, GeneradorTickets.java
package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.TipoServicio;
import com.water.sauce.sellPoint.domain.enums.TipoTicket;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;

import java.time.Instant;
import java.util.List;

public record TicketImpreso(TipoTicket tipo, long folio, Instant fecha,
                            TipoServicio tipoServicio, List<LineaTicket> lineas,
                            Dinero total, Dinero montoRecibido, Dinero cambio) {

    public TicketImpreso {
        if (tipo == null) {
            throw new ValidacionException("El tipo de ticket es obligatorio");
        }
        if (folio <= 0) {
            throw new ValidacionException("El folio debe ser mayor a cero");
        }
        if (fecha == null) {
            throw new ValidacionException("La fecha es obligatoria");
        }
        if (tipoServicio == null) {
            throw new ValidacionException("El tipo de servicio es obligatorio");
        }
        if (lineas == null || lineas.isEmpty()) {
            throw new ValidacionException("El ticket debe tener al menos una línea");
        }
        boolean llevaTotales = total != null && montoRecibido != null && cambio != null;
        boolean sinTotales = total == null && montoRecibido == null && cambio == null;
        if (tipo == TipoTicket.CLIENTE && !llevaTotales) {
            throw new ValidacionException(
                    "El ticket de cliente requiere total, monto recibido y cambio");
        }
        if (tipo != TipoTicket.CLIENTE && !sinTotales) {
            throw new ValidacionException(
                    "Los tickets de cocina y barra no llevan totales");
        }
        lineas = List.copyOf(lineas);
    }
}
