package com.water.sauce.sellPoint.domain.model;

public record LineaTicket(String nombre, int cantidad, String nota,
                          Dinero precioUnitario, Dinero subtotal) {

    public LineaTicket {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la línea es obligatorio");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        if ((precioUnitario == null) != (subtotal == null)) {
            throw new IllegalArgumentException(
                    "El precio unitario y el subtotal van juntos o ninguno");
        }
    }
}