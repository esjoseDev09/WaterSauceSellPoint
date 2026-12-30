package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.CategoriaProducto;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Producto {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final String codigo;
    private String nombre;
    private Dinero precio;
    private CategoriaProducto categoria;
    private boolean activo;

    @Builder
    private Producto(UUID id, String codigo, String nombre, Dinero precio,
                     CategoriaProducto categoria, Boolean activo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("El código es obligatorio");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.codigo = codigo;
        this.activo = activo != null ? activo : true;
        actualizar(nombre, precio, categoria);
    }

    public void actualizar(String nombre, Dinero precio,
                           CategoriaProducto categoria) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre es obligatorio");
        }
        if (precio == null || !precio.esPositivo()) {
            throw new ValidacionException("El precio debe ser mayor a cero");
        }
        if (categoria == null) {
            throw new ValidacionException("La categoría es obligatoria");
        }
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    public void desactivar() {
        this.activo = false;
    }

    public void reactivar() {
        this.activo = true;
    }
}
