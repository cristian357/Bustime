package com.example.demo.paraderos.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.paraderos.dto.ParaderoPatchRequest;
import com.example.demo.paraderos.dto.ParaderoRequest;
import com.example.demo.paraderos.model.Paradero;
import com.example.demo.paraderos.repository.ParaderoRepository;
import com.example.demo.rutas.model.Ruta;
import com.example.demo.rutas.repository.RutaRepository;

/**
 * Logica de negocio de paraderos.
 */
@Service
@Transactional(readOnly = true)
public class ParaderoService {

	private final ParaderoRepository repository;
	private final RutaRepository rutaRepository;

	public ParaderoService(ParaderoRepository repository, RutaRepository rutaRepository) {
		this.repository = repository;
		this.rutaRepository = rutaRepository;
	}

	public List<Paradero> listar(Long idParadero) {
		if (idParadero == null) {
			return repository.findAll();
		}
		return repository.findById(idParadero).map(List::of).orElseGet(List::of);
	}

	public Optional<Paradero> buscarPorId(Long id) {
		return repository.findById(id);
	}

	@Transactional
	public Paradero crear(ParaderoRequest request) {
		Paradero paradero = new Paradero();
		aplicar(paradero, request);
		return repository.save(paradero);
	}

	@Transactional
	public Optional<Paradero> reemplazar(Long id, ParaderoRequest request) {
		Optional<Paradero> encontrado = repository.findById(id);
		if (encontrado.isEmpty()) {
			return Optional.empty();
		}
		Paradero paradero = encontrado.get();
		aplicar(paradero, request);
		return Optional.of(repository.save(paradero));
	}

	@Transactional
	public Optional<Paradero> actualizarParcial(Long id, ParaderoPatchRequest request) {
		Optional<Paradero> encontrado = repository.findById(id);
		if (encontrado.isEmpty()) {
			return Optional.empty();
		}
		Paradero paradero = encontrado.get();

		if (request.idRuta() != null) {
			paradero.setRuta(obtenerRuta(request.idRuta()));
		}
		if (request.orden() != null) {
			paradero.setOrden(request.orden());
		}
		if (request.nombreParadero() != null) {
			paradero.setNombreParadero(request.nombreParadero().trim());
		}
		if (request.ubicacion() != null) {
			paradero.setUbicacion(request.ubicacion().trim());
		}
		if (request.latitud() != null) {
			paradero.setLatitud(request.latitud());
		}
		if (request.longitud() != null) {
			paradero.setLongitud(request.longitud());
		}

		return Optional.of(repository.save(paradero));
	}

	@Transactional
	public boolean eliminar(Long id) {
		if (!repository.existsById(id)) {
			return false;
		}
		repository.deleteById(id);
		return true;
	}

	private void aplicar(Paradero paradero, ParaderoRequest request) {
		paradero.setRuta(obtenerRuta(request.idRuta()));
		paradero.setOrden(request.orden());
		paradero.setNombreParadero(request.nombreParadero().trim());
		paradero.setUbicacion(request.ubicacion().trim());
		paradero.setLatitud(request.latitud());
		paradero.setLongitud(request.longitud());
	}

	/** Verifica que la ruta referenciada exista (integridad referencial). */
	private Ruta obtenerRuta(Long idRuta) {
		return rutaRepository.findById(idRuta)
				.orElseThrow(() -> new BadRequestException("idRuta no corresponde a una ruta existente"));
	}

}
