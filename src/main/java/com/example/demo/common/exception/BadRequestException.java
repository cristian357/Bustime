package com.example.demo.common.exception;

/**
 * Se lanza cuando la peticion es invalida por reglas de negocio
 * (datos incorrectos o parametros no validos).
 * Se traduce a HTTP 400 por el manejador global de excepciones.
 */
public class BadRequestException extends RuntimeException {

	public BadRequestException(String message) {
		super(message);
	}
}
