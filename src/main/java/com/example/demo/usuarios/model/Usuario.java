package com.example.demo.usuarios.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Usuario del sistema (M05. Cuentas, Acceso y Perfil).
 *
 * Persistido en MySQL mediante JPA. La contraseña se recibe en las peticiones
 * pero nunca se expone en las respuestas (se mapea a {@code UsuarioResponse}
 * sin {@code contrasena}); no se hashea porque el módulo no implementa
 * autenticación (contrato existente del módulo).
 */
@Entity
@Table(name = "usuario")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String nombre;

	@Column(nullable = false, unique = true, length = 150)
	private String correo;

	// WRITE_ONLY: se recibe en el body pero nunca se serializa en respuestas.
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@Column(nullable = false, length = 255)
	private String contrasena;

	@Column(nullable = false, length = 50)
	private String rol;     // Ej: ADMINISTRADOR, USUARIO

	@Column(nullable = false, length = 20)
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
