package com.example.demo.common.exception;

/**
 * Se lanza cuando un recurso solicitado no existe.
 * Se traduce a HTTP 404 por el manejador global de excepciones.
 */
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String message) {
		super(message);
	}
}
