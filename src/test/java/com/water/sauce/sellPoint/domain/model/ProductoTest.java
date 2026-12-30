package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.CategoriaProducto;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoTest {

    private Producto.ProductoBuilder base() {
        return Producto.builder()
                .codigo("101")
                .nombre("Hamburguesa")
                .precio(Dinero.de("50"))
                .categoria(CategoriaProducto.COCINA);
    }

    @Test
    @DisplayName("Nace activo y con ID generado automáticamente")
    void pruebaDeProductoNaceActivoYConIdGenerado() {
        Producto producto = base().build();
        assertNotNull(producto.getId());
        assertTrue(producto.isActivo());
        assertEquals("101", producto.getCodigo());
        assertEquals(Dinero.de("50"), producto.getPrecio());
    }

    @Test
    @DisplayName("Se puede reconstruir con ID y estado proporcionados")
    void pruebaDeProductoReconstruyeConIdYEstadoProporcionados() {
        UUID id = UUID.randomUUID();
        Producto producto = base().id(id).activo(false).build();
        assertEquals(id, producto.getId());
        assertFalse(producto.isActivo());
    }

    @Test
    @DisplayName("Código, nombre y categoría son obligatorios")
    void pruebaDeProductoCodigoNombreYCategoriaSonObligatorios() {
        assertThrows(ValidacionException.class, () -> base().codigo(" ").build());
        assertThrows(ValidacionException.class, () -> base().nombre(null).build());
        assertThrows(ValidacionException.class, () -> base().categoria(null).build());
    }

    @Test
    @DisplayName("Precio debe ser mayor a cero")
    void pruebaDeProductoPrecioDebeSerMayorACero() {
        assertThrows(ValidacionException.class, () -> base().precio(null).build());
        assertThrows(ValidacionException.class, () -> base().precio(Dinero.CERO).build());
    }

    @Test
    @DisplayName("Actualiza nombre, precio y categoría")
    void pruebaDeProductoActualizaNombrePrecioYCategoria() {
        Producto producto = base().build();
        producto.actualizar("Malteada", Dinero.de("30"), CategoriaProducto.BARRA);
        assertEquals("Malteada", producto.getNombre());
        assertEquals(Dinero.de("30"), producto.getPrecio());
        assertEquals(CategoriaProducto.BARRA, producto.getCategoria());
    }

    @Test
    @DisplayName("Actualizar aplica las mismas validaciones")
    void pruebaDeProductoActualizarAplicaLasMismasValidaciones() {
        Producto producto = base().build();
        assertThrows(ValidacionException.class, () -> producto.actualizar("", Dinero.de("30"), CategoriaProducto.BARRA));
        assertThrows(ValidacionException.class, () -> producto.actualizar("Malteada", Dinero.CERO, CategoriaProducto.BARRA));
        assertEquals("Hamburguesa", producto.getNombre());
    }

    @Test
    @DisplayName("Se puede desactivar y reactivar")
    void pruebaDeProductoDesactivaYReactiva() {
        Producto producto = base().build();
        producto.desactivar();
        assertFalse(producto.isActivo());
        producto.reactivar();
        assertTrue(producto.isActivo());
    }

    @Test
    @DisplayName("La igualdad es por ID")
    void pruebaDeProductoLaIgualdadEsPorId() {
        UUID id = UUID.randomUUID();
        Producto a = base().id(id).build();
        Producto b = base().id(id).nombre("Otro nombre").build();
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, base().build());
    }
    @Test
    @DisplayName("El código no puede ser nulo")
    void pruebaDeProductoCodigoNoPuedeSerNulo() {
        assertThrows(ValidacionException.class, () -> base().codigo(null).build());
    }
}
