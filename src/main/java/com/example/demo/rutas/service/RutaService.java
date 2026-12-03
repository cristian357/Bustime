package com.example.demo.rutas.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ConflictException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.rutas.dto.RutaPatchRequest;
import com.example.demo.rutas.dto.RutaRequest;
import com.example.demo.rutas.model.Ruta;
import com.example.demo.rutas.repository.RutaRepository;

/**
 * Logica de negocio de rutas.
 */
@Service
@Transactional(readOnly = true)
public class RutaService {

	private static final List<String> EMPRESAS_PERMITIDAS = List.of("BASA", "COOBURQUIN", "TUCM");

	private final RutaRepository repository;

	public RutaService(RutaRepository repository) {
		this.repository = repository;
	}

	public List<Ruta> listar(String empresa) {
		List<Ruta> todas = repository.findAll();
		if (empresa == null || empresa.isBlank()) {
			return todas;
		}
		String filtro = empresa.trim().toLowerCase(Locale.ROOT);
		return todas.stream()
				.filter(r -> r.getEmpresa() != null
						&& r.getEmpresa().toLowerCase(Locale.ROOT).equals(filtro))
				.toList();
	}

	public Optional<Ruta> buscarPorId(Long id) {
		validarId(id);
		return repository.findById(id);
	}

	@Transactional
	public Ruta crear(RutaRequest request) {
		Ruta ruta = new Ruta();
		aplicar(ruta, request);
		requireValid(ruta);
		return repository.save(ruta);
	}

	@Transactional
	public Ruta actualizar(Long id, RutaRequest request) {
		validarId(id);
		Ruta ruta = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada"));
		aplicar(ruta, request);
		requireValid(ruta);
		return repository.save(ruta);
	}

	@Transactional
	public Ruta actualizarParcial(Long id, RutaPatchRequest request) {
		validarId(id);
		Ruta ruta = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada"));

		if (request.numeroRuta() != null) {
			ruta.setNumeroRuta(request.numeroRuta().trim());
		}
		if (request.empresa() != null) {
			ruta.setEmpresa(request.empresa().trim());
		}
		if (request.origen() != null) {
			ruta.setOrigen(request.origen().trim());
		}
		if (request.destino() != null) {
			ruta.setDestino(request.destino().trim());
		}
		if (request.estado() != null) {
			ruta.setEstado(request.estado().trim());
		}

		requireValid(ruta);
		return repository.save(ruta);
	}

	@Transactional
	public void eliminar(Long id) {
		validarId(id);
		if (!repository.existsById(id)) {
			throw new ResourceNotFoundException("Ruta no encontrada");
		}
		try {
			repository.deleteById(id);
			repository.flush();
		} catch (org.springframework.dao.DataIntegrityViolationException ex) {
			throw new ConflictException("No se puede eliminar la ruta porque tiene paraderos asociados");
		}
	}

	private void aplicar(Ruta ruta, RutaRequest request) {
		ruta.setNumeroRuta(request.numeroRuta().trim());
		ruta.setEmpresa(request.empresa().trim());
		ruta.setOrigen(request.origen().trim());
		ruta.setDestino(request.destino().trim());
		ruta.setEstado(request.estado().trim());
	}

	private void requireValid(Ruta ruta) {
		if (isBlank(ruta.getNumeroRuta())) {
			throw new BadRequestException("numeroRuta es obligatorio");
		}
		if (isBlank(ruta.getEmpresa())) {
			throw new BadRequestException("empresa es obligatoria");
		}
		if (isBlank(ruta.getOrigen())) {
			throw new BadRequestException("origen es obligatorio");
		}
		if (isBlank(ruta.getDestino())) {
			throw new BadRequestException("destino es obligatorio");
		}
		if (isBlank(ruta.getEstado())
				|| !(ruta.getEstado().equalsIgnoreCase("Activa") || ruta.getEstado().equalsIgnoreCase("Inactiva"))) {
			throw new BadRequestException("estado debe ser 'Activa' o 'Inactiva'");
		}
		if (!rutaPermitida(ruta)) {
			throw new BadRequestException("ruta no permitida para la empresa indicada");
		}
	}

	/** Rutas incluidas en BusTime por empresa (regla de negocio existente). */
	private boolean rutaPermitida(Ruta ruta) {
		String empresa = ruta.getEmpresa() == null ? "" : ruta.getEmpresa().toUpperCase(Locale.ROOT);
		String numero = ruta.getNumeroRuta();
		if (!EMPRESAS_PERMITIDAS.contains(empresa)) {
			return false;
		}
		return switch (empresa) {
			case "BASA" -> List.of("1", "6", "33", "36").contains(numero);
			case "COOBURQUIN" -> List.of("8", "10", "14", "16", "38").contains(numero);
			case "TUCM" -> List.of("19", "20", "22").contains(numero);
			default -> false;
		};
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
