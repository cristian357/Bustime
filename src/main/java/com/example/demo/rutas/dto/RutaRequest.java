package com.example.demo.rutas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para crear o reemplazar una ruta (POST / PUT).
 */
public record RutaRequest(

		@NotBlank(message = "numeroRuta es obligatorio")
		@Size(max = 20, message = "numeroRuta no puede superar 20 caracteres")
		String numeroRuta,

		@NotBlank(message = "empresa es obligatoria")
		@Size(max = 100, message = "empresa no puede superar 100 caracteres")
		String empresa,

		@NotBlank(message = "origen es obligatorio")
		@Size(max = 150, message = "origen no puede superar 150 caracteres")
		String origen,

		@NotBlank(message = "destino es obligatorio")
		@Size(max = 150, message = "destino no puede superar 150 caracteres")
		String destino,

		@NotBlank(message = "estado es obligatorio")
		@Pattern(regexp = "(?i)Activa|Inactiva", message = "estado debe ser 'Activa' o 'Inactiva'")
		String estado) {
}
