package com.water.sauce.sellPoint.domain.service;

import com.water.sauce.sellPoint.domain.enums.CategoriaProducto;
import com.water.sauce.sellPoint.domain.enums.TipoTicket;
import com.water.sauce.sellPoint.domain.exception.EstadoInvalidoException;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import com.water.sauce.sellPoint.domain.model.ItemPedido;
import com.water.sauce.sellPoint.domain.model.LineaTicket;
import com.water.sauce.sellPoint.domain.model.Pedido;
import com.water.sauce.sellPoint.domain.model.TicketImpreso;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GeneradorTickets {

    public List<TicketImpreso> generar(Pedido pedido) {
        if (pedido == null) {
            throw new ValidacionException("El pedido es obligatorio");
        }
        if (!pedido.isCobrado()) {
            throw new EstadoInvalidoException("El pedido debe estar cobrado para generar tickets");
        }
        if (pedido.getFolio() == null) {
            throw new EstadoInvalidoException("El pedido debe tener folio para generar tickets");
        }

        List<TicketImpreso> tickets = new ArrayList<>();
        tickets.add(ticketCliente(pedido));
        ticketDePreparacion(pedido, CategoriaProducto.COCINA, TipoTicket.COCINA)
                .ifPresent(tickets::add);
        ticketDePreparacion(pedido, CategoriaProducto.BARRA, TipoTicket.BARRA)
                .ifPresent(tickets::add);
        return List.copyOf(tickets);
    }

    private TicketImpreso ticketCliente(Pedido pedido) {
        List<LineaTicket> lineas = pedido.getItems().stream()
                .map(this::lineaConPrecio)
                .toList();
        return new TicketImpreso(TipoTicket.CLIENTE, pedido.getFolio(), pedido.getFecha(),
                pedido.getTipoServicio(), lineas, pedido.calcularTotal(),
                pedido.getMontoRecibido(), pedido.getCambio());
    }

    private Optional<TicketImpreso> ticketDePreparacion(Pedido pedido,
                                                        CategoriaProducto categoria,
                                                        TipoTicket tipo) {
        List<LineaTicket> lineas = pedido.getItems().stream()
                .filter(item -> item.getProducto().getCategoria() == categoria)
                .map(this::lineaSinPrecio)
                .toList();
        if (lineas.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new TicketImpreso(tipo, pedido.getFolio(), pedido.getFecha(),
                pedido.getTipoServicio(), lineas, null, null, null));
    }

    private LineaTicket lineaConPrecio(ItemPedido item) {
        return new LineaTicket(item.getProducto().getNombre(), item.getCantidad(),
                item.getNota(), item.getPrecioUnitario(), item.getSubtotal());
    }

    private LineaTicket lineaSinPrecio(ItemPedido item) {
        return new LineaTicket(item.getProducto().getNombre(), item.getCantidad(),
                item.getNota(), null, null);
    }
}