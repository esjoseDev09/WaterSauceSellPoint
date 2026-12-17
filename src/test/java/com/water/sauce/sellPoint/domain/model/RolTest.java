package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.Permiso;
import com.water.sauce.sellPoint.domain.enums.Rol;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RolTest {

    @Test
    @DisplayName("El administrador debe tener todos los permisos disponibles")
    void pruebaDeRolAdministradorTieneTodosLosPermisos() {
        for (Permiso permiso : Permiso.values()) {
            assertTrue(Rol.ADMINISTRADOR.tienePermiso(permiso));
        }
    }

    @Test
    @DisplayName("Empleado nivel 1 puede ver reportes pero no puede gestionar usuarios")
    void pruebaDeRolNivel1VeReportesPeroNoGestionaUsuarios() {
        assertTrue(Rol.EMPLEADO_NIVEL_1.tienePermiso(Permiso.VER_REPORTES_VENTAS));
        assertFalse(Rol.EMPLEADO_NIVEL_1.tienePermiso(Permiso.GESTIONAR_USUARIOS));
    }

    @Test
    @DisplayName("Empleado nivel 2 solo puede cobrar pedidos, no crear productos ni ver reportes")
    void pruebaDeRolNivel2SoloCreaYCobraPedidos() {
        assertTrue(Rol.EMPLEADO_NIVEL_2.tienePermiso(Permiso.COBRAR_PEDIDO));
        assertFalse(Rol.EMPLEADO_NIVEL_2.tienePermiso(Permiso.CREAR_PRODUCTO));
        assertFalse(Rol.EMPLEADO_NIVEL_2.tienePermiso(Permiso.VER_REPORTES_VENTAS));
    }
}
