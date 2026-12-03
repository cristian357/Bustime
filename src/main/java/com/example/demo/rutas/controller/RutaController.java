package com.example.demo.rutas.controller;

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
import com.example.demo.rutas.dto.RutaPatchRequest;
import com.example.demo.rutas.dto.RutaRequest;
import com.example.demo.rutas.model.Ruta;
import com.example.demo.rutas.service.RutaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Endpoints REST de gestion de rutas. Capa fina: delega en {@link RutaService}.
 */
@RestController
@RequestMapping("/api/rutas")
@Tag(name = "Rutas", description = "Gestion de rutas de transporte")
public class RutaController {

	private final RutaService service;

	public RutaController(RutaService service) {
		this.service = service;
	}

	@Operation(summary = "Listar rutas", description = "Opcionalmente filtra por empresa")
	@GetMapping
	public ResponseEntity<List<Ruta>> listar(@RequestParam(required = false) String empresa) {
		return ResponseEntity.ok(service.listar(empresa));
	}

	@Operation(summary = "Consultar ruta por ID")
	@GetMapping("/{id}")
	public ResponseEntity<Ruta> consultar(@PathVariable Long id) {
		Ruta ruta = service.buscarPorId(id)
				.orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada"));
		return ResponseEntity.ok(ruta);
	}

	@Operation(summary = "Registrar ruta")
	@PostMapping
	public ResponseEntity<Ruta> crear(@Valid @RequestBody RutaRequest request) {
		Ruta creada = service.crear(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(creada.getId()).toUri();
		return ResponseEntity.created(location).body(creada);
	}

	@Operation(summary = "Actualizar ruta completamente")
	@PutMapping("/{id}")
	public ResponseEntity<Ruta> actualizar(@PathVariable Long id, @Valid @RequestBody RutaRequest request) {
		return ResponseEntity.ok(service.actualizar(id, request));
	}

	@Operation(summary = "Actualizar ruta parcialmente")
	@PatchMapping("/{id}")
	public ResponseEntity<Ruta> actualizarParcial(@PathVariable Long id, @Valid @RequestBody RutaPatchRequest request) {
		return ResponseEntity.ok(service.actualizarParcial(id, request));
	}

	@Operation(summary = "Eliminar ruta")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
