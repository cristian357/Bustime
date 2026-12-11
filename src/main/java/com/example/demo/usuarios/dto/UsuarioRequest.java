package com.example.demo.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para crear o reemplazar un usuario (POST / PUT).
 */
public record UsuarioRequest(

		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 100, message = "El nombre no puede superar 100 caracteres")
		String nombre,

		@NotBlank(message = "El correo es obligatorio y debe tener un formato válido")
		@Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$",
				message = "El correo es obligatorio y debe tener un formato válido")
		@Size(max = 150, message = "El correo no puede superar 150 caracteres")
		String correo,

		@NotBlank(message = "La contraseña es obligatoria y debe tener mínimo 6 caracteres")
		@Size(min = 6, max = 255, message = "La contraseña es obligatoria y debe tener mínimo 6 caracteres")
		String contrasena,

		@NotBlank(message = "El rol es obligatorio")
		@Size(max = 50, message = "El rol no puede superar 50 caracteres")
		String rol,

		@NotBlank(message = "El estado es obligatorio y debe ser ACTIVO o INACTIVO")
		@Pattern(regexp = "(?i)ACTIVO|INACTIVO",
				message = "El estado es obligatorio y debe ser ACTIVO o INACTIVO")
		String estado) {
}
