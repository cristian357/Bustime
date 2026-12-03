package com.example.demo.paraderos.controller;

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

import com.example.demo.paraderos.dto.ParaderoPatchRequest;
import com.example.demo.paraderos.dto.ParaderoRequest;
import com.example.demo.paraderos.model.Paradero;
import com.example.demo.paraderos.service.ParaderoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Endpoints REST de gestion de paraderos. Capa fina: delega en {@link ParaderoService}.
 */
@RestController
@RequestMapping("/api/paraderos")
@Tag(name = "Paraderos", description = "Gestion de paraderos")
public class ParaderoController {

	private final ParaderoService service;

	public ParaderoController(ParaderoService service) {
		this.service = service;
	}

	@Operation(summary = "Listar paraderos", description = "Opcionalmente filtra por idParadero")
	@GetMapping
	public ResponseEntity<List<Paradero>> listar(@RequestParam(required = false) Long idParadero) {
		return ResponseEntity.ok(service.listar(idParadero));
	}

	@Operation(summary = "Consultar paradero por ID")
	@GetMapping("/{id}")
	public ResponseEntity<Paradero> buscarPorId(@PathVariable Long id) {
		return service.buscarPorId(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@Operation(summary = "Registrar paradero")
	@PostMapping
	public ResponseEntity<Paradero> crear(@Valid @RequestBody ParaderoRequest request) {
		Paradero creado = service.crear(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(creado.getIdParadero()).toUri();
		return ResponseEntity.status(HttpStatus.CREATED).location(location).body(creado);
	}

	@Operation(summary = "Reemplazar paradero")
	@PutMapping("/{id}")
	public ResponseEntity<Paradero> reemplazar(@PathVariable Long id, @Valid @RequestBody ParaderoRequest request) {
		return service.reemplazar(id, request)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@Operation(summary = "Actualizar paradero parcialmente")
	@PatchMapping("/{id}")
	public ResponseEntity<Paradero> actualizarParcial(@PathVariable Long id,
			@Valid @RequestBody ParaderoPatchRequest request) {
		return service.actualizarParcial(id, request)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@Operation(summary = "Eliminar paradero")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		if (service.eliminar(id)) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();
	}
}
