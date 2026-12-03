package com.example.demo.common.web;

import java.time.Instant;
import java.util.List;

/**
 * Cuerpo de error homogeneo para todas las respuestas de error de la API.
 *
 * @param timestamp   momento en que se produjo el error (ISO-8601, UTC)
 * @param status      codigo de estado HTTP
 * @param error       nombre canonico del estado HTTP
 * @param message     mensaje legible del error
 * @param path        ruta de la peticion que fallo
 * @param fieldErrors errores de validacion por campo (solo en 400 de validacion)
 */
public record ApiError(
		Instant timestamp,
		int status,
		String error,
		String message,
		String path,
		List<FieldError> fieldErrors) {

	public static ApiError of(int status, String error, String message, String path) {
		return new ApiError(Instant.now(), status, error, message, path, List.of());
	}

	public static ApiError of(int status, String error, String message, String path, List<FieldError> fieldErrors) {
		return new ApiError(Instant.now(), status, error, message, path, fieldErrors);
	}

	/**
	 * Error de validacion asociado a un campo concreto.
	 */
	public record FieldError(String field, String message) {
	}
}
