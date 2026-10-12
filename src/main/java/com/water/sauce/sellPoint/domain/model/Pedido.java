package com.water.sauce.sellPoint.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Pedido {
    private final UUID id;
    private final UUID creadoPorId;
    private final LocalDateTime fecha;
    private final List<ItemPedido> items = new ArrayList<>();
    private Dinero montoRecibido;
    private Dinero cambio;
    private boolean cancelado;

    public Pedido(UUID creadoPorId) {
        this.id = UUID.randomUUID();
        this.creadoPorId = creadoPorId;
        this.fecha = LocalDateTime.now();
    }

    public void agregarItem(Producto producto, int cantidad, String nota) {
        items.add(new ItemPedido(producto, cantidad, nota));
    }

    public void quitarItem(int indice) {
        items.remove(indice);
    }

    public Dinero calcularTotal() {
        return items.stream()
                .map(ItemPedido::getSubtotal)
                .reduce(Dinero.CERO, Dinero::sumar);
    }

    public void cobrar(Dinero montoRecibido) {
        if (items.isEmpty()) {
            throw new IllegalStateException("El pedido no tiene productos");
        }
        Dinero total = calcularTotal();
        if (montoRecibido == null || montoRecibido.esMenorQue(total)) {
            throw new IllegalArgumentException("El monto recibido es menor al total");
        }
        this.montoRecibido = montoRecibido;
        this.cambio = montoRecibido.restar(total);
    }

    public void cancelar() {
        this.cancelado = true;
    }

    public boolean puedeSerCanceladoPor(Usuario usuario) {
        if (usuario.tienePermiso(Permiso.CANCELAR_PEDIDO)) {
            return true;
        }
        return usuario.tienePermiso(Permiso.CANCELAR_PEDIDO_PROPIO)
                && creadoPorId.equals(usuario.getId());
    }

    public UUID getId() { return id; }
    public UUID getCreadoPorId() { return creadoPorId; }
    public LocalDateTime getFecha() { return fecha; }
    public List<ItemPedido> getItems() { return List.copyOf(items); }
    public Dinero getMontoRecibido() { return montoRecibido; }
    public Dinero getCambio() { return cambio; }
    public boolean isCancelado() { return cancelado; }
}
