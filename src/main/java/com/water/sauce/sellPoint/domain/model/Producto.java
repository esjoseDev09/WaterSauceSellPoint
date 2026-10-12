package com.water.sauce.sellPoint.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public class Producto {
    private final UUID id;
    private final String codigo;
    private String nombre;
    private BigDecimal precio;
    private CategoriaProducto categoria;
    private boolean activo;

    public Producto(String codigo, String nombre, BigDecimal precio,
                    CategoriaProducto categoria) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio");
        }
        this.id = UUID.randomUUID();
        this.codigo = codigo;
        this.activo = true;
        actualizar(nombre, precio, categoria);
    }

    public void actualizar(String nombre, BigDecimal precio,
                           CategoriaProducto categoria) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (precio == null || precio.signum() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    public void desactivar() { this.activo = false; }
    public void reactivar() { this.activo = true; }

    public UUID getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public BigDecimal getPrecio() { return precio; }
    public CategoriaProducto getCategoria() { return categoria; }
    public boolean isActivo() { return activo; }
}
