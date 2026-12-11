package com.example.demo.usuarios.dto;

import com.example.demo.usuarios.model.Usuario;

/**
 * Datos de salida de un usuario. NUNCA incluye {@code contrasena}.
 */
public record UsuarioResponse(
		Long id,
		String nombre,
		String correo,
		String rol,
		String estado) {

	public static UsuarioResponse from(Usuario usuario) {
		return new UsuarioResponse(
				usuario.getId(),
				usuario.getNombre(),
				usuario.getCorreo(),
				usuario.getRol(),
				usuario.getEstado());
	}
}
