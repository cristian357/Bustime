package com.example.demo.novedades.controller;

import java.net.URI;
import java.util.List;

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

import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.novedades.dto.NovedadPatchRequest;
import com.example.demo.novedades.dto.NovedadRequest;
import com.example.demo.novedades.model.Novedad;
import com.example.demo.novedades.service.NovedadService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Endpoints REST de gestion de novedades. Capa fina: delega en {@link NovedadService}.
 */
@RestController
@RequestMapping("/api/novedades")
@Tag(name = "Novedades", description = "Gestion de novedades de rutas")
public class NovedadController {

	private final NovedadService service;

	public NovedadController(NovedadService service) {
		this.service = service;
	}

	@Operation(summary = "Listar novedades", description = "Opcionalmente filtra por estado")
	@GetMapping
	public ResponseEntity<List<Novedad>> listar(@RequestParam(required = false) String estado) {
		return ResponseEntity.ok(service.listar(estado));
	}

	@Operation(summary = "Consultar novedad por ID")
	@GetMapping("/{id}")
	public ResponseEntity<Novedad> consultar(@PathVariable Long id) {
		Novedad novedad = service.buscarPorId(id)
				.orElseThrow(() -> new ResourceNotFoundException("Novedad no encontrada"));
		return ResponseEntity.ok(novedad);
	}

	@Operation(summary = "Registrar novedad")
	@PostMapping
	public ResponseEntity<Novedad> crear(@Valid @RequestBody NovedadRequest request) {
		Novedad creada = service.crear(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(creada.getId()).toUri();
		return ResponseEntity.created(location).body(creada);
	}

	@Operation(summary = "Actualizar novedad completamente")
	@PutMapping("/{id}")
	public ResponseEntity<Novedad> actualizar(@PathVariable Long id, @Valid @RequestBody NovedadRequest request) {
		return ResponseEntity.ok(service.actualizar(id, request));
	}

	@Operation(summary = "Actualizar novedad parcialmente")
	@PatchMapping("/{id}")
	public ResponseEntity<Novedad> actualizarParcial(@PathVariable Long id,
			@Valid @RequestBody NovedadPatchRequest request) {
		return ResponseEntity.ok(service.actualizarParcial(id, request));
	}

	@Operation(summary = "Eliminar novedad")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
