package com.example.demo.paraderos.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para crear o reemplazar un paradero (POST / PUT).
 */
public record ParaderoRequest(

		@NotNull(message = "idRuta es obligatorio")
		@Positive(message = "idRuta debe ser mayor que 0")
		Long idRuta,

		@NotNull(message = "orden es obligatorio")
		@Min(value = 0, message = "orden no puede ser negativo")
		Integer orden,

		@NotBlank(message = "nombreParadero es obligatorio")
		@Size(max = 100, message = "nombreParadero no puede superar 100 caracteres")
		String nombreParadero,

		@NotBlank(message = "ubicacion es obligatoria")
		@Size(max = 150, message = "ubicacion no puede superar 150 caracteres")
		String ubicacion,

		@DecimalMin(value = "-90", message = "latitud debe estar entre -90 y 90")
		@DecimalMax(value = "90", message = "latitud debe estar entre -90 y 90")
		BigDecimal latitud,

		@DecimalMin(value = "-180", message = "longitud debe estar entre -180 y 180")
		@DecimalMax(value = "180", message = "longitud debe estar entre -180 y 180")
		BigDecimal longitud) {
}
