package com.example.demo.bus.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para actualizacion parcial de un bus (PATCH).
 * Todos los campos son opcionales; solo se actualizan los enviados (no nulos).
 */
public record BusPatchRequest(

		@Size(max = 20, message = "placa no puede superar 20 caracteres")
		String placa,

		@Size(max = 50, message = "numeroInterno no puede superar 50 caracteres")
		String numeroInterno,

		@Size(max = 100, message = "empresa no puede superar 100 caracteres")
		String empresa,

		@Positive(message = "capacidad debe ser mayor que 0")
		Integer capacidad,

		@Size(max = 30, message = "estado no puede superar 30 caracteres")
		String estado) {
}
