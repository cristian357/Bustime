package com.example.demo.novedades.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para crear o reemplazar una novedad (POST / PUT).
 */
public record NovedadRequest(

		@NotBlank(message = "titulo es obligatorio")
		@Size(max = 150, message = "titulo no puede superar 150 caracteres")
		String titulo,

		@NotBlank(message = "descripcion es obligatoria")
		@Size(max = 1000, message = "descripcion no puede superar 1000 caracteres")
		String descripcion,

		@NotBlank(message = "numeroRuta es obligatorio")
		@Size(max = 20, message = "numeroRuta no puede superar 20 caracteres")
		String numeroRuta,

		@NotNull(message = "fecha es obligatoria")
		LocalDate fecha,

		@NotBlank(message = "estado es obligatorio")
		@Pattern(regexp = "(?i)Activa|Finalizada", message = "estado debe ser 'Activa' o 'Finalizada'")
		String estado) {
}
