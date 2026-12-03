package com.example.demo.bus.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.bus.dto.BusPatchRequest;
import com.example.demo.bus.dto.BusRequest;
import com.example.demo.bus.model.Buses;
import com.example.demo.bus.repository.BusRepository;
import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class BusServiceTest {

	@Mock
	private BusRepository repository;

	@InjectMocks
	private BusService service;

	private BusRequest request(String placa) {
		return new BusRequest(placa, "01", "Transmilenio", 80, "Activa");
	}

	@Test
	void crearGuardaBusCuandoPlacaNoExiste() {
		when(repository.existsPlacaInOtherBus(anyString(), any())).thenReturn(false);
		when(repository.save(any(Buses.class))).thenAnswer(inv -> inv.getArgument(0));

		Buses result = service.crear(request("ABC123"));

		assertThat(result.getPlaca()).isEqualTo("ABC123");
		verify(repository).save(any(Buses.class));
	}

	@Test
	void crearFallaSiPlacaDuplicada() {
		when(repository.existsPlacaInOtherBus("ABC123", null)).thenReturn(true);

		assertThatThrownBy(() -> service.crear(request("ABC123")))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("placa");
		verify(repository, never()).save(any());
	}

	@Test
	void actualizarLanzaNotFoundSiNoExiste() {
		when(repository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.actualizar(99L, request("X1")))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void eliminarLanzaNotFoundSiNoExiste() {
		when(repository.existsById(5L)).thenReturn(false);

		assertThatThrownBy(() -> service.eliminar(5L))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(repository, never()).deleteById(anyLong());
	}

	@Test
	void idInvalidoEsRechazado() {
		assertThatThrownBy(() -> service.buscarPorId(0L)).isInstanceOf(BadRequestException.class);
		assertThatThrownBy(() -> service.buscarPorId(-3L)).isInstanceOf(BadRequestException.class);
	}

	@Test
	void listarFiltraPorEmpresaSinDistinguirMayusculas() {
		Buses a = new Buses(1L, "A", "1", "Transmilenio", 80, "Activa");
		Buses b = new Buses(2L, "B", "2", "Otra", 40, "Activa");
		when(repository.findAll()).thenReturn(List.of(a, b));

		List<Buses> result = service.listar("transmilenio");

		assertThat(result).containsExactly(a);
	}

	@Test
	void patchActualizaSoloCamposEnviados() {
		Buses existente = new Buses(1L, "A", "1", "Transmilenio", 80, "Activa");
		when(repository.findById(1L)).thenReturn(Optional.of(existente));
		when(repository.existsPlacaInOtherBus(anyString(), anyLong())).thenReturn(false);
		when(repository.save(any(Buses.class))).thenAnswer(inv -> inv.getArgument(0));

		Buses result = service.actualizarParcial(1L,
				new BusPatchRequest(null, null, null, 100, null));

		assertThat(result.getCapacidad()).isEqualTo(100);
		assertThat(result.getPlaca()).isEqualTo("A");
		assertThat(result.getEmpresa()).isEqualTo("Transmilenio");
	}

	@Test
	void patchRechazaCamposObligatoriosVaciados() {
		Buses existente = new Buses(1L, "A", "1", "Transmilenio", 80, "Activa");
		when(repository.findById(1L)).thenReturn(Optional.of(existente));

		assertThatThrownBy(() -> service.actualizarParcial(1L,
				new BusPatchRequest(null, null, "  ", null, null)))
				.isInstanceOf(BadRequestException.class);
	}
}
