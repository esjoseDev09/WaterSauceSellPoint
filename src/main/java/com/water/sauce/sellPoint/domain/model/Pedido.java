package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.TipoServicio;
import com.water.sauce.sellPoint.domain.exception.EstadoInvalidoException;
import com.water.sauce.sellPoint.domain.exception.MontoInsuficienteException;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Pedido {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final UUID creadoPorId;
    private final Instant fecha;
    private final List<ItemPedido> items;
    private Long folio;
    private Dinero montoRecibido;
    private TipoServicio tipoServicio;

    @Builder
    private Pedido(UUID id, Long folio, UUID creadoPorId, Instant fecha,
                   TipoServicio tipoServicio, List<ItemPedido> items, Dinero montoRecibido) {
        if (creadoPorId == null) {
            throw new ValidacionException("El creador del pedido es obligatorio");
        }
        if (fecha == null) {
            throw new ValidacionException("La fecha del pedido es obligatoria");
        }
        if (folio != null && folio <= 0) {
            throw new ValidacionException("El folio debe ser mayor a cero");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.folio = folio;
        this.creadoPorId = creadoPorId;
        this.fecha = fecha;
        this.tipoServicio = tipoServicio != null ? tipoServicio : TipoServicio.COMER_AQUI;
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.montoRecibido = montoRecibido;
        if (montoRecibido != null
                && (this.items.isEmpty() || montoRecibido.esMenorQue(calcularTotal()))) {
            throw new ValidacionException(
                    "Un pedido cobrado debe tener productos y un monto suficiente");
        }    }

    public static Pedido nuevo(UUID creadoPorId, Clock reloj) {
        if (reloj == null) {
            throw new ValidacionException("El reloj es obligatorio");
        }
        return Pedido.builder()
                .creadoPorId(creadoPorId)
                .fecha(reloj.instant())
                .build();
    }

    public void agregarItem(Producto producto, int cantidad, String nota) {
        validarNoCobrado();
        if (producto == null || !producto.isActivo()) {
            throw new ValidacionException("Solo se pueden agregar productos activos");
        }
        items.add(ItemPedido.builder()
                .producto(producto)
                .cantidad(cantidad)
                .nota(nota)
                .build());
    }

    public void quitarItem(int indice) {
        validarNoCobrado();
        validarIndice(indice);
        items.remove(indice);
    }

    public void cambiarCantidad(int indice, int nuevaCantidad) {
        validarNoCobrado();
        validarIndice(indice);
        items.set(indice, items.get(indice).conCantidad(nuevaCantidad));
    }

    public Dinero calcularTotal() {
        return items.stream()
                .map(ItemPedido::getSubtotal)
                .reduce(Dinero.CERO, Dinero::sumar);
    }

    public void cobrar(Dinero montoRecibido) {
        validarNoCobrado();
        if (items.isEmpty()) {
            throw new EstadoInvalidoException("El pedido no tiene productos");
        }
        if (montoRecibido == null) {
            throw new ValidacionException("El monto recibido es obligatorio");
        }
        Dinero total = calcularTotal();
        if (montoRecibido.esMenorQue(total)) {
            throw new MontoInsuficienteException(total, montoRecibido);
        }
        this.montoRecibido = montoRecibido;
    }
    public void asignarFolio(long nuevoFolio) {
        if (nuevoFolio <= 0) {
            throw new ValidacionException("El folio debe ser mayor a cero");
        }
        if (folio != null) {
            throw new EstadoInvalidoException("El pedido ya tiene folio asignado");
        }
        this.folio = nuevoFolio;
    }

    public boolean isCobrado() {
        return montoRecibido != null;
    }

    public Dinero getCambio() {
        return isCobrado() ? montoRecibido.restar(calcularTotal()) : null;
    }

    public List<ItemPedido> getItems() {
        return List.copyOf(items);
    }

    private void validarNoCobrado() {
        if (isCobrado()) {
            throw new EstadoInvalidoException("El pedido ya fue cobrado y no admite cambios");
        }
    }

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= items.size()) {
            throw new ValidacionException("La posición del item no es válida");
        }
    }

    public void cambiarTipoServicio(TipoServicio nuevoTipo) {
        validarNoCobrado();
        if (nuevoTipo == null) {
            throw new ValidacionException("El tipo de servicio es obligatorio");
        }
        this.tipoServicio = nuevoTipo;
    }
}