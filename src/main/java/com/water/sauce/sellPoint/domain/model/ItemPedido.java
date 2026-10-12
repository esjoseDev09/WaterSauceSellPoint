package com.water.sauce.sellPoint.domain.model;

public class ItemPedido {
    private final Producto producto;
    private final Dinero precioUnitario;
    private final String nota;
    private int cantidad;

    public ItemPedido(Producto producto, int cantidad, String nota) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio");
        }
        validarCantidad(cantidad);
        this.producto = producto;
        this.precioUnitario = producto.getPrecio();
        this.cantidad = cantidad;
        this.nota = nota;
    }

    public void cambiarCantidad(int nuevaCantidad) {
        validarCantidad(nuevaCantidad);
        this.cantidad = nuevaCantidad;
    }

    public Dinero getSubtotal() {
        return precioUnitario.por(cantidad);
    }

    private static void validarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
    }

    public Producto getProducto() { return producto; }
    public Dinero getPrecioUnitario() { return precioUnitario; }
    public String getNota() { return nota; }
    public int getCantidad() { return cantidad; }
}
