package com.example.demo.bus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para crear o reemplazar un bus (POST / PUT).
 */
public record BusRequest(

		@NotBlank(message = "placa es obligatoria")
		@Size(max = 20, message = "placa no puede superar 20 caracteres")
		String placa,

		@NotBlank(message = "numeroInterno es obligatorio")
		@Size(max = 50, message = "numeroInterno no puede superar 50 caracteres")
		String numeroInterno,

		@NotBlank(message = "empresa es obligatoria")
		@Size(max = 100, message = "empresa no puede superar 100 caracteres")
		String empresa,

		@NotNull(message = "capacidad es obligatoria")
		@Positive(message = "capacidad debe ser mayor que 0")
		Integer capacidad,

		@NotBlank(message = "estado es obligatorio")
		@Size(max = 30, message = "estado no puede superar 30 caracteres")
		String estado) {
}
