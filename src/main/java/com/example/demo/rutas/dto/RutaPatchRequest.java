package com.example.demo.rutas.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para actualizacion parcial de una ruta (PATCH).
 */
public record RutaPatchRequest(

		@Size(max = 20, message = "numeroRuta no puede superar 20 caracteres")
		String numeroRuta,

		@Size(max = 100, message = "empresa no puede superar 100 caracteres")
		String empresa,

		@Size(max = 150, message = "origen no puede superar 150 caracteres")
		String origen,

		@Size(max = 150, message = "destino no puede superar 150 caracteres")
		String destino,

		@Pattern(regexp = "(?i)Activa|Inactiva", message = "estado debe ser 'Activa' o 'Inactiva'")
		String estado) {
}
