package com.example.demo.common.web;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ConflictException;
import com.example.demo.common.exception.ResourceNotFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

/**
 * Manejador centralizado de excepciones.
 * Garantiza un formato de error homogeneo ({@link ApiError}) y evita
 * filtrar informacion interna sensible al cliente.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	/** Errores de validacion Bean Validation sobre el cuerpo de la peticion. */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpServletRequest request) {
		List<ApiError.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> new ApiError.FieldError(error.getField(), error.getDefaultMessage()))
				.toList();
		return build(HttpStatus.BAD_REQUEST, "Bad Request", "Validacion fallida", request, fieldErrors);
	}

	/** Errores de validacion sobre parametros de ruta/query (@Validated). */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex,
			HttpServletRequest request) {
		List<ApiError.FieldError> fieldErrors = ex.getConstraintViolations().stream()
				.map(v -> new ApiError.FieldError(v.getPropertyPath().toString(), v.getMessage()))
				.toList();
		return build(HttpStatus.BAD_REQUEST, "Bad Request", "Parametro no valido", request, fieldErrors);
	}

	/** Cuerpo JSON malformado o tipo incorrecto. */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiError> handleMessageNotReadable(HttpMessageNotReadableException ex,
			HttpServletRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Bad Request", "Cuerpo de la peticion mal formado o incompleto",
				request, List.of());
	}

	/** Tipo de parametro no convertible (p. ej. id no numerico). */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
			HttpServletRequest request) {
		String message = "Parametro '" + ex.getName() + "' con valor no valido";
		return build(HttpStatus.BAD_REQUEST, "Bad Request", message, request, List.of());
	}

	/** Parametro obligatorio ausente. */
	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiError> handleMissingParameter(MissingServletRequestParameterException ex,
			HttpServletRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Bad Request", "Parametro obligatorio ausente: " + ex.getParameterName(),
				request, List.of());
	}

	/** Regla de negocio -> 400. */
	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ApiError> handleBadRequest(BadRequestException ex, HttpServletRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request, List.of());
	}

	/** Recurso inexistente -> 404. */
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
		return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request, List.of());
	}

	/** Metodo HTTP no soportado en el recurso -> 405. */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiError> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
			HttpServletRequest request) {
		return build(HttpStatus.METHOD_NOT_ALLOWED, "Method Not Allowed",
				"Metodo HTTP no soportado para esta ruta", request, List.of());
	}

	/** Ruta no encontrada -> 404. */
	@ExceptionHandler({ NoResourceFoundException.class, NoHandlerFoundException.class })
	public ResponseEntity<ApiError> handleNoResource(Exception ex, HttpServletRequest request) {
		return build(HttpStatus.NOT_FOUND, "Not Found", "Recurso no encontrado", request, List.of());
	}

	/** Conflicto / restriccion de integridad -> 409. */
	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ApiError> handleConflict(ConflictException ex, HttpServletRequest request) {
		return build(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request, List.of());
	}

	/** Violacion de restricciones de base de datos -> 409 (sin exponer detalles internos). */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
		log.warn("Violacion de integridad de datos en {}: {}", request.getRequestURI(), ex.getMessage());
		return build(HttpStatus.CONFLICT, "Conflict",
				"La operacion viola una restriccion de integridad de datos", request, List.of());
	}

	/**
	 * Cualquier otro error no controlado -> 500 sin detalles internos.
	 * Las excepciones de Spring que implementan {@link ErrorResponse}
	 * (p. ej. 415 Unsupported Media Type, 406) conservan su codigo de estado;
	 * los manejadores especificos de arriba tienen prioridad.
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> handleUnexpected(Exception ex, HttpServletRequest request) {
		if (ex instanceof ErrorResponse er) {
			HttpStatus status = HttpStatus.resolve(er.getStatusCode().value());
			if (status == null) {
				status = HttpStatus.INTERNAL_SERVER_ERROR;
			}
			String message = er.getBody() != null && er.getBody().getDetail() != null
					? er.getBody().getDetail()
					: status.getReasonPhrase();
			return build(status, status.getReasonPhrase(), message, request, List.of());
		}
		log.error("Error no controlado en {}", request.getRequestURI(), ex);
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
				"Ocurrio un error interno. Consulte los registros del servidor.", request, List.of());
	}

	private ResponseEntity<ApiError> build(HttpStatus status, String error, String message, HttpServletRequest request,
			List<ApiError.FieldError> fieldErrors) {
		ApiError body = ApiError.of(status.value(), error, message, request.getRequestURI(), fieldErrors);
		return ResponseEntity.status(status).body(body);
	}
}
