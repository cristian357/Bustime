package com.proyecto.usuarios.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Modelo del recurso "Usuario" (Módulo M05. Cuentas, Acceso y Perfil).
 * Los datos se guardan en una lista en memoria (sin base de datos).
 */
public class Usuario {

    private Long id;
    private String nombre;
    private String correo;

    // WRITE_ONLY: se recibe en el body (POST/PUT/PATCH) pero nunca se devuelve en las respuestas.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String contrasena;

    private String rol;     // Ej: ADMINISTRADOR, USUARIO
    private String estado;  // ACTIVO o INACTIVO

    public Usuario() {
    }

    public Usuario(Long id, String nombre, String correo, String contrasena, String rol, String estado) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
        this.rol = rol;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
