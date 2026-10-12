package com.water.sauce.sellPoint.domain.model;

import java.util.EnumSet;
import java.util.Set;

import static com.water.sauce.sellPoint.domain.model.Permiso.*;

public enum Rol {
    ADMINISTRADOR(EnumSet.allOf(Permiso.class)),
    EMPLEADO_NIVEL_1(EnumSet.of(
            VER_REPORTES_VENTAS, CREAR_PRODUCTO, EDITAR_PRODUCTO,
            ELIMINAR_PRODUCTO, CREAR_PEDIDO, COBRAR_PEDIDO,
            CANCELAR_PEDIDO)),
    EMPLEADO_NIVEL_2(EnumSet.of(
            CREAR_PEDIDO, COBRAR_PEDIDO, CANCELAR_PEDIDO_PROPIO));

    private final Set<Permiso> permisos;

    Rol(Set<Permiso> permisos) {
        this.permisos = permisos;
    }

    public boolean tienePermiso(Permiso permiso) {
        return permisos.contains(permiso);
    }

    public Set<Permiso> getPermisos() {
        return Set.copyOf(permisos);
    }
}
