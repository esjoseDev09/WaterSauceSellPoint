package com.water.sauce.sellPoint.domain.enums;

import java.util.EnumSet;
import java.util.Set;

import static com.water.sauce.sellPoint.domain.enums.Permiso.COBRAR_PEDIDO;
import static com.water.sauce.sellPoint.domain.enums.Permiso.CREAR_PRODUCTO;
import static com.water.sauce.sellPoint.domain.enums.Permiso.VER_REPORTES_VENTAS;
import static com.water.sauce.sellPoint.domain.enums.Permiso.CREAR_PEDIDO;
import static com.water.sauce.sellPoint.domain.enums.Permiso.ELIMINAR_PRODUCTO;
import static com.water.sauce.sellPoint.domain.enums.Permiso.EDITAR_PRODUCTO;

public enum Rol {
    ADMINISTRADOR(EnumSet.allOf(Permiso.class)),
    EMPLEADO_NIVEL_1(EnumSet.of(
            VER_REPORTES_VENTAS, CREAR_PRODUCTO, EDITAR_PRODUCTO,
            ELIMINAR_PRODUCTO, CREAR_PEDIDO, COBRAR_PEDIDO)),
    EMPLEADO_NIVEL_2(EnumSet.of(
            CREAR_PEDIDO, COBRAR_PEDIDO));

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
