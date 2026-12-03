package com.example.demo.common.exception;

/**
 * Se lanza cuando la peticion entra en conflicto con el estado actual
 * (por ejemplo, un valor duplicado o una restriccion de integridad).
 * Se traduce a HTTP 409 por el manejador global de excepciones.
 */
public class ConflictException extends RuntimeException {

	public ConflictException(String message) {
		super(message);
	}
}
