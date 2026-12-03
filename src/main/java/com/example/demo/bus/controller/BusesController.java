package com.example.demo.bus.controller;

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

import com.example.demo.bus.dto.BusPatchRequest;
import com.example.demo.bus.dto.BusRequest;
import com.example.demo.bus.model.Buses;
import com.example.demo.bus.service.BusService;
import com.example.demo.common.exception.ResourceNotFoundException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Endpoints REST de gestion de buses. Capa fina: delega en {@link BusService}.
 */
@RestController
@RequestMapping("/api/buses")
@Tag(name = "Buses", description = "Gestion de la flota de buses")
public class BusesController {

	private final BusService service;

	public BusesController(BusService service) {
		this.service = service;
	}

	@Operation(summary = "Listar buses", description = "Opcionalmente filtra por empresa")
	@GetMapping
	public ResponseEntity<List<Buses>> listar(
			@RequestParam(required = false) String empresa) {
		return ResponseEntity.ok(service.listar(empresa));
	}

	@Operation(summary = "Consultar bus por ID")
	@GetMapping("/{id}")
	public ResponseEntity<Buses> consultar(@PathVariable Long id) {
		Buses bus = service.buscarPorId(id)
				.orElseThrow(() -> new ResourceNotFoundException("Vehiculo no encontrado"));
		return ResponseEntity.ok(bus);
	}

	@Operation(summary = "Registrar bus")
	@PostMapping
	public ResponseEntity<Buses> crear(@Valid @RequestBody BusRequest request) {
		Buses creado = service.crear(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(creado.getId()).toUri();
		return ResponseEntity.created(location).body(creado);
	}

	@Operation(summary = "Actualizar bus completamente")
	@PutMapping("/{id}")
	public ResponseEntity<Buses> actualizar(@PathVariable Long id, @Valid @RequestBody BusRequest request) {
		return ResponseEntity.ok(service.actualizar(id, request));
	}

	@Operation(summary = "Actualizar bus parcialmente")
	@PatchMapping("/{id}")
	public ResponseEntity<Buses> actualizarParcial(@PathVariable Long id, @Valid @RequestBody BusPatchRequest request) {
		return ResponseEntity.ok(service.actualizarParcial(id, request));
	}

	@Operation(summary = "Eliminar bus")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
