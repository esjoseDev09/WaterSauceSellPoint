package com.water.sauce.sellPoint.domain.model;

import java.util.UUID;

public class Usuario {
    private final UUID id;
    private String nombre;
    private final String username;
    private String passwordHash;
    private Rol rol;
    private boolean activo;

    public Usuario(String nombre, String username, String passwordHash,
                   Rol rol) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El username es obligatorio");
        }
        if (rol == null) {
            throw new IllegalArgumentException("El rol es obligatorio");
        }
        this.id = UUID.randomUUID();
        this.nombre = nombre;
        this.username = username;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.activo = true;
    }

    public boolean tienePermiso(Permiso permiso) {
        return activo && rol.tienePermiso(permiso);
    }

    public void cambiarRol(Rol nuevoRol) { this.rol = nuevoRol; }
    public void desactivar() { this.activo = false; }
    public void reactivar() { this.activo = true; }

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Rol getRol() { return rol; }
    public boolean isActivo() { return activo; }
}
