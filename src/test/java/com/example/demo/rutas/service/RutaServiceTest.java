package com.example.demo.rutas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.rutas.dto.RutaRequest;
import com.example.demo.rutas.model.Ruta;
import com.example.demo.rutas.repository.RutaRepository;

@ExtendWith(MockitoExtension.class)
class RutaServiceTest {

	@Mock
	private RutaRepository repository;

	@InjectMocks
	private RutaService service;

	private RutaRequest request(String empresa, String numero, String estado) {
		return new RutaRequest(numero, empresa, "Origen", "Destino", estado);
	}

	@Test
	void crearRutaPermitidaFunciona() {
		when(repository.save(any(Ruta.class))).thenAnswer(inv -> inv.getArgument(0));

		Ruta r = service.crear(request("BASA", "1", "Activa"));

		assertThat(r.getEmpresa()).isEqualTo("BASA");
		assertThat(r.getNumeroRuta()).isEqualTo("1");
	}

	@Test
	void crearRutaNoPermitidaFalla() {
		assertThatThrownBy(() -> service.crear(request("BASA", "999", "Activa")))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("no permitida");
	}

	@Test
	void empresaNoPermitidaFalla() {
		assertThatThrownBy(() -> service.crear(request("OTRA", "1", "Activa")))
				.isInstanceOf(BadRequestException.class);
	}

	@Test
	void estadoInvalidoFalla() {
		assertThatThrownBy(() -> service.crear(request("BASA", "1", "Rota")))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("estado");
	}

	@Test
	void empresaCaseInsensitive() {
		when(repository.save(any(Ruta.class))).thenAnswer(inv -> inv.getArgument(0));

		Ruta r = service.crear(request("basa", "6", "Activa"));

		assertThat(r.getNumeroRuta()).isEqualTo("6");
	}

	@Test
	void rutaPermitidaCooburquin() {
		when(repository.save(any(Ruta.class))).thenAnswer(inv -> inv.getArgument(0));

		Ruta r = service.crear(request("COOBURQUIN", "14", "Inactiva"));

		assertThat(r.getEstado()).isEqualTo("Inactiva");
	}

	@Test
	void actualizarInexistenteFalla() {
		when(repository.findById(3L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.actualizar(3L, request("BASA", "1", "Activa")))
				.isInstanceOf(com.example.demo.common.exception.ResourceNotFoundException.class);
	}
}
