package com.water.sauce.sellPoint.domain.model;

import com.water.sauce.sellPoint.domain.enums.Permiso;
import com.water.sauce.sellPoint.domain.enums.Rol;
import com.water.sauce.sellPoint.domain.exception.ValidacionException;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Usuario {
    @EqualsAndHashCode.Include
    private final UUID id;
    private String nombre;
    private final String username;
    private String passwordHash;
    private Rol rol;
    private boolean activo;

    @Builder
    private Usuario(UUID id, String nombre, String username, String passwordHash,
                    Rol rol, Boolean activo) {
        if (username == null || username.isBlank()) {
            throw new ValidacionException("El username es obligatorio");
        }
        if (rol == null) {
            throw new ValidacionException("El rol es obligatorio");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.nombre = nombre;
        this.username = username;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.activo = activo != null ? activo : true;
    }

    public boolean tienePermiso(Permiso permiso) {
        return activo && rol.tienePermiso(permiso);
    }

    public void cambiarRol(Rol nuevoRol) {
        if (nuevoRol == null) {
            throw new ValidacionException("El rol no puede ser nulo");
        }
        this.rol = nuevoRol;
    }

    public void desactivar() {
        this.activo = false;
    }

    public void reactivar() {
        this.activo = true;
    }
}
