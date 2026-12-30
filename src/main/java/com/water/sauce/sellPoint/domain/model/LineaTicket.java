package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.exception.ValidacionException;

public record LineaTicket(String nombre, int cantidad, String nota,
                          Dinero precioUnitario, Dinero subtotal) {

    public LineaTicket {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre de la línea es obligatorio");
        }
        if (cantidad <= 0) {
            throw new ValidacionException("La cantidad debe ser mayor a cero");
        }
        if ((precioUnitario == null) != (subtotal == null)) {
            throw new ValidacionException(
                    "El precio unitario y el subtotal van juntos o ninguno");
        }
    }
}