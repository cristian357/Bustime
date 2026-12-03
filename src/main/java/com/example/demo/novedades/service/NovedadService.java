package com.example.demo.novedades.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.novedades.dto.NovedadPatchRequest;
import com.example.demo.novedades.dto.NovedadRequest;
import com.example.demo.novedades.model.Novedad;
import com.example.demo.novedades.repository.NovedadRepository;

/**
 * Logica de negocio de novedades.
 */
@Service
@Transactional(readOnly = true)
public class NovedadService {

	private final NovedadRepository repository;

	public NovedadService(NovedadRepository repository) {
		this.repository = repository;
	}

	public List<Novedad> listar(String estado) {
		List<Novedad> todas = repository.findAll();
		if (estado == null || estado.isBlank()) {
			return todas;
		}
		String filtro = estado.trim().toLowerCase(Locale.ROOT);
		return todas.stream()
				.filter(n -> n.getEstado() != null
						&& n.getEstado().toLowerCase(Locale.ROOT).equals(filtro))
				.toList();
	}

	public Optional<Novedad> buscarPorId(Long id) {
		validarId(id);
		return repository.findById(id);
	}

	@Transactional
	public Novedad crear(NovedadRequest request) {
		Novedad novedad = new Novedad();
		aplicar(novedad, request);
		return repository.save(novedad);
	}

	@Transactional
	public Novedad actualizar(Long id, NovedadRequest request) {
		validarId(id);
		Novedad novedad = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Novedad no encontrada"));
		aplicar(novedad, request);
		return repository.save(novedad);
	}

	@Transactional
	public Novedad actualizarParcial(Long id, NovedadPatchRequest request) {
		validarId(id);
		Novedad novedad = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Novedad no encontrada"));

		if (request.titulo() != null) {
			novedad.setTitulo(request.titulo().trim());
		}
		if (request.descripcion() != null) {
			novedad.setDescripcion(request.descripcion().trim());
		}
		if (request.numeroRuta() != null) {
			novedad.setNumeroRuta(request.numeroRuta().trim());
		}
		if (request.fecha() != null) {
			novedad.setFecha(request.fecha());
		}
		if (request.estado() != null) {
			novedad.setEstado(request.estado().trim());
		}

		requireValid(novedad);
		return repository.save(novedad);
	}

	@Transactional
	public void eliminar(Long id) {
		validarId(id);
		if (!repository.existsById(id)) {
			throw new ResourceNotFoundException("Novedad no encontrada");
		}
		repository.deleteById(id);
	}

	private void aplicar(Novedad novedad, NovedadRequest request) {
		novedad.setTitulo(request.titulo().trim());
		novedad.setDescripcion(request.descripcion().trim());
		novedad.setNumeroRuta(request.numeroRuta().trim());
		novedad.setFecha(request.fecha());
		novedad.setEstado(request.estado().trim());
	}

	private void requireValid(Novedad novedad) {
		if (isBlank(novedad.getTitulo())) {
			throw new BadRequestException("titulo es obligatorio");
		}
		if (isBlank(novedad.getDescripcion())) {
			throw new BadRequestException("descripcion es obligatoria");
		}
		if (isBlank(novedad.getNumeroRuta())) {
			throw new BadRequestException("numeroRuta es obligatorio");
		}
		if (novedad.getFecha() == null) {
			throw new BadRequestException("fecha es obligatoria");
		}
		if (isBlank(novedad.getEstado())
				|| !(novedad.getEstado().equalsIgnoreCase("Activa")
						|| novedad.getEstado().equalsIgnoreCase("Finalizada"))) {
			throw new BadRequestException("estado debe ser 'Activa' o 'Finalizada'");
		}
	}

	private void validarId(Long id) {
		if (id == null || id <= 0) {
			throw new BadRequestException("El ID no es valido");
		}
	}

	private boolean isBlank(String s) {
		return s == null || s.isBlank();
	}
}
