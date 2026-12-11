package com.example.demo.usuarios.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.example.demo.usuarios.dto.UsuarioPatchRequest;
import com.example.demo.usuarios.dto.UsuarioRequest;
import com.example.demo.usuarios.dto.UsuarioResponse;
import com.example.demo.usuarios.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Endpoints REST de gestión de usuarios. Capa fina: delega en {@link UsuarioService}.
 */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Gestión de usuarios")
public class UsuarioController {

	private final UsuarioService service;

	public UsuarioController(UsuarioService service) {
		this.service = service;
	}

	@Operation(summary = "Listar usuarios", description = "Filtros opcionales rol y estado (case-insensitive)")
	@GetMapping
	public ResponseEntity<List<UsuarioResponse>> listar(@RequestParam(required = false) String rol,
			@RequestParam(required = false) String estado) {
		List<UsuarioResponse> usuarios = service.listar(rol, estado).stream()
				.map(UsuarioResponse::from)
				.toList();
		return ResponseEntity.ok(usuarios);
	}

	@Operation(summary = "Consultar usuario por ID")
	@GetMapping("/{id}")
	public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(UsuarioResponse.from(service.buscarPorId(id)));
	}

	@Operation(summary = "Registrar usuario")
	@PostMapping
	public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
		UsuarioResponse creado = UsuarioResponse.from(service.crear(request));
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(creado.id()).toUri();
		return ResponseEntity.status(HttpStatus.CREATED).location(location).body(creado);
	}

	@Operation(summary = "Reemplazar usuario (actualización completa)")
	@PutMapping("/{id}")
	public ResponseEntity<UsuarioResponse> actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
		return ResponseEntity.ok(UsuarioResponse.from(service.actualizar(id, request)));
	}

	@Operation(summary = "Actualizar usuario parcialmente")
	@PatchMapping("/{id}")
	public ResponseEntity<UsuarioResponse> actualizarParcial(@PathVariable Long id,
			@Valid @RequestBody UsuarioPatchRequest request) {
		return ResponseEntity.ok(UsuarioResponse.from(service.actualizarParcial(id, request)));
	}

	@Operation(summary = "Eliminar usuario")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
