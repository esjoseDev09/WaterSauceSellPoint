package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.Permiso;
import com.water.sauce.sellPoint.domain.enums.Rol;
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

class UsuarioTest {

    @Test
    @DisplayName("Nace activo y con ID generado automáticamente")
    void pruebaDeUsuarioNaceActivoYConIdGenerado() {
        Usuario usuario = Usuario.builder()
                .nombre("Ana")
                .username("ana")
                .rol(Rol.EMPLEADO_NIVEL_2)
                .build();
        assertNotNull(usuario.getId());
        assertTrue(usuario.isActivo());
        assertEquals("ana", usuario.getUsername());
        assertEquals(Rol.EMPLEADO_NIVEL_2, usuario.getRol());
    }

    @Test
    @DisplayName("Se puede reconstruir con ID y estado proporcionados")
    void pruebaDeUsuarioReconstruyeConIdYEstadoProporcionados() {
        UUID id = UUID.randomUUID();
        Usuario usuario = Usuario.builder()
                .id(id)
                .nombre("Luis")
                .username("luis")
                .rol(Rol.EMPLEADO_NIVEL_1)
                .activo(false)
                .build();
        assertEquals(id, usuario.getId());
        assertFalse(usuario.isActivo());
    }

    @Test
    @DisplayName("Username y rol son obligatorios")
    void pruebaDeUsuarioUsernameYRolSonObligatorios() {
        assertThrows(ValidacionException.class, () ->
                Usuario.builder()
                        .nombre("Ana")
                        .username(null)
                        .rol(Rol.EMPLEADO_NIVEL_2)
                        .build());
        assertThrows(ValidacionException.class, () ->
                Usuario.builder()
                        .nombre("Ana")
                        .username("ana")
                        .rol(null)
                        .build());
    }

    @Test
    @DisplayName("tienePermiso() es verdadero solo si está activo y su rol incluye el permiso")
    void pruebaDeUsuarioTienePermisoSegunSuRolSoloMientrasEstaActivo() {
        Usuario usuarioActivo = Usuario.builder()
                .nombre("Ana")
                .username("ana")
                .rol(Rol.EMPLEADO_NIVEL_2)
                .build();
        assertTrue(usuarioActivo.tienePermiso(Permiso.COBRAR_PEDIDO));
        assertFalse(usuarioActivo.tienePermiso(Permiso.CREAR_PRODUCTO));

        usuarioActivo.desactivar();
        assertFalse(usuarioActivo.tienePermiso(Permiso.COBRAR_PEDIDO));
    }

    @Test
    @DisplayName("Cambia de rol y rechaza null")
    void pruebaDeUsuarioCambiaDeRolYRechazaNull() {
        Usuario usuario = Usuario.builder()
                .nombre("Ana")
                .username("ana")
                .rol(Rol.EMPLEADO_NIVEL_2)
                .build();
        usuario.cambiarRol(Rol.EMPLEADO_NIVEL_1);
        assertEquals(Rol.EMPLEADO_NIVEL_1, usuario.getRol());

        assertThrows(ValidacionException.class, () -> usuario.cambiarRol(null));
    }

    @Test
    @DisplayName("La igualdad es por ID")
    void pruebaDeUsuarioLaIgualdadEsPorId() {
        UUID id = UUID.randomUUID();
        Usuario a = Usuario.builder()
                .id(id)
                .nombre("Ana")
                .username("ana")
                .rol(Rol.EMPLEADO_NIVEL_2)
                .build();
        Usuario b = Usuario.builder()
                .id(id)
                .nombre("Otro nombre")
                .username("otro")
                .rol(Rol.ADMINISTRADOR)
                .build();
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, Usuario.builder()
                .nombre("Ana")
                .username("ana")
                .rol(Rol.EMPLEADO_NIVEL_2)
                .build());
    }

    @Test
    @DisplayName("Se puede desactivar y reactivar")
    void pruebaDeUsuarioDesactivaYReactiva() {
        Usuario usuario = Usuario.builder()
                .nombre("Ana")
                .username("ana")
                .rol(Rol.EMPLEADO_NIVEL_2)
                .build();
        usuario.desactivar();
        assertFalse(usuario.isActivo());
        usuario.reactivar();
        assertTrue(usuario.isActivo());
    }
    @Test
    @DisplayName("El username no puede estar en blanco")
    void pruebaDeUsuarioUsernameNoPuedeEstarEnBlanco() {
        assertThrows(ValidacionException.class, () ->
                Usuario.builder()
                        .nombre("Ana")
                        .username("  ")
                        .rol(Rol.EMPLEADO_NIVEL_2)
                        .build());
    }
}
