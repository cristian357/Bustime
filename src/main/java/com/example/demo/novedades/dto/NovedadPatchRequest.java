package com.example.demo.novedades.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para actualizacion parcial de una novedad (PATCH).
 */
public record NovedadPatchRequest(

		@Size(max = 150, message = "titulo no puede superar 150 caracteres")
		String titulo,

		@Size(max = 1000, message = "descripcion no puede superar 1000 caracteres")
		String descripcion,

		@Size(max = 20, message = "numeroRuta no puede superar 20 caracteres")
		String numeroRuta,

		LocalDate fecha,

		@Pattern(regexp = "(?i)Activa|Finalizada", message = "estado debe ser 'Activa' o 'Finalizada'")
		String estado) {
}
