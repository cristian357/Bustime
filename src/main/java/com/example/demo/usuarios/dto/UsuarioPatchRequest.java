package com.example.demo.usuarios.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para actualización parcial de un usuario (PATCH).
 * Todos los campos son opcionales; los nulos no modifican. Campos enviados
 * (no nulos) se validan; la validez del registro resultante se re-verifica
 * en {@code UsuarioService}.
 */
public record UsuarioPatchRequest(

		@Size(max = 100, message = "El nombre no puede superar 100 caracteres")
		String nombre,

		@Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$",
				message = "El correo es obligatorio y debe tener un formato válido")
		@Size(max = 150, message = "El correo no puede superar 150 caracteres")
		String correo,

		@Size(min = 6, max = 255, message = "La contraseña es obligatoria y debe tener mínimo 6 caracteres")
		String contrasena,

		@Size(max = 50, message = "El rol no puede superar 50 caracteres")
		String rol,

		@Pattern(regexp = "(?i)ACTIVO|INACTIVO",
				message = "El estado es obligatorio y debe ser ACTIVO o INACTIVO")
		String estado) {
}
