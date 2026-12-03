package com.example.demo.bus.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.bus.dto.BusPatchRequest;
import com.example.demo.bus.dto.BusRequest;
import com.example.demo.bus.model.Buses;
import com.example.demo.bus.repository.BusRepository;
import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ResourceNotFoundException;

/**
 * Logica de negocio de la gestion de buses.
 */
@Service
@Transactional(readOnly = true)
public class BusService {

	private final BusRepository repository;

	public BusService(BusRepository repository) {
		this.repository = repository;
	}

	public List<Buses> listar(String empresa) {
		List<Buses> todos = repository.findAll();
		if (empresa == null || empresa.isBlank()) {
			return todos;
		}
		String filtro = empresa.trim().toLowerCase(Locale.ROOT);
		return todos.stream()
				.filter(b -> b.getEmpresa() != null
						&& b.getEmpresa().toLowerCase(Locale.ROOT).equals(filtro))
				.toList();
	}

	public Optional<Buses> buscarPorId(Long id) {
		validarId(id);
		return repository.findById(id);
	}

	@Transactional
	public Buses crear(BusRequest request) {
		Buses bus = new Buses();
		aplicar(bus, request);
		validarPlacaUnica(bus.getPlaca(), null);
		return repository.save(bus);
	}

	@Transactional
	public Buses actualizar(Long id, BusRequest request) {
		validarId(id);
		Buses bus = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Vehiculo no encontrado"));
		validarPlacaUnica(request.placa().trim(), id);
		aplicar(bus, request);
		return repository.save(bus);
	}

	@Transactional
	public Buses actualizarParcial(Long id, BusPatchRequest request) {
		validarId(id);
		Buses bus = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Vehiculo no encontrado"));

		if (request.placa() != null) {
			bus.setPlaca(request.placa().trim());
		}
		if (request.numeroInterno() != null) {
			bus.setNumeroInterno(request.numeroInterno().trim());
		}
		if (request.empresa() != null) {
			bus.setEmpresa(request.empresa().trim());
		}
		if (request.capacidad() != null) {
			bus.setCapacidad(request.capacidad());
		}
		if (request.estado() != null) {
			bus.setEstado(request.estado().trim());
		}

		requireValid(bus);
		validarPlacaUnica(bus.getPlaca(), id);
		return repository.save(bus);
	}

	@Transactional
	public void eliminar(Long id) {
		validarId(id);
		if (!repository.existsById(id)) {
			throw new ResourceNotFoundException("Vehiculo no encontrado");
		}
		repository.deleteById(id);
	}

	private void aplicar(Buses bus, BusRequest request) {
		bus.setPlaca(request.placa().trim());
		bus.setNumeroInterno(request.numeroInterno().trim());
		bus.setEmpresa(request.empresa().trim());
		bus.setCapacidad(request.capacidad());
		bus.setEstado(request.estado().trim());
	}

	private void requireValid(Buses bus) {
		if (isBlank(bus.getPlaca())) {
			throw new BadRequestException("placa es obligatoria");
		}
		if (isBlank(bus.getNumeroInterno())) {
			throw new BadRequestException("numeroInterno es obligatorio");
		}
		if (isBlank(bus.getEmpresa())) {
			throw new BadRequestException("empresa es obligatoria");
		}
		if (bus.getCapacidad() == null || bus.getCapacidad() <= 0) {
			throw new BadRequestException("capacidad debe ser mayor que 0");
		}
		if (isBlank(bus.getEstado())) {
			throw new BadRequestException("estado es obligatorio");
		}
	}

	private void validarPlacaUnica(String placa, Long id) {
		if (repository.existsPlacaInOtherBus(placa, id)) {
			throw new BadRequestException("La placa ya esta registrada");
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
