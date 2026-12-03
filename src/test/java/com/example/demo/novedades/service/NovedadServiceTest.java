package com.example.demo.novedades.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.novedades.dto.NovedadPatchRequest;
import com.example.demo.novedades.dto.NovedadRequest;
import com.example.demo.novedades.model.Novedad;
import com.example.demo.novedades.repository.NovedadRepository;

@ExtendWith(MockitoExtension.class)
class NovedadServiceTest {

	@Mock
	private NovedadRepository repository;

	@InjectMocks
	private NovedadService service;

	private NovedadRequest request(String estado) {
		return new NovedadRequest("Titulo", "Descripcion", "1", LocalDate.of(2026, 12, 3), estado);
	}

	@Test
	void crearConEstadoActivaFunciona() {
		when(repository.save(any(Novedad.class))).thenAnswer(inv -> inv.getArgument(0));

		Novedad n = service.crear(request("Activa"));

		assertThat(n.getEstado()).isEqualTo("Activa");
		assertThat(n.getFecha()).isEqualTo(LocalDate.of(2026, 12, 3));
	}

	@Test
	void patchActualizaSoloEnviados() {
		Novedad existente = new Novedad(1L, "T", "D", "1", LocalDate.of(2026, 1, 1), "Activa");
		when(repository.findById(1L)).thenReturn(Optional.of(existente));
		when(repository.save(any(Novedad.class))).thenAnswer(inv -> inv.getArgument(0));

		Novedad r = service.actualizarParcial(1L,
				new NovedadPatchRequest(null, null, null, null, "Finalizada"));

		assertThat(r.getEstado()).isEqualTo("Finalizada");
		assertThat(r.getTitulo()).isEqualTo("T");
	}

	@Test
	void actualizarInexistenteFalla() {
		when(repository.findById(9L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.actualizar(9L, request("Activa")))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void eliminarInexistenteFalla() {
		when(repository.existsById(9L)).thenReturn(false);

		assertThatThrownBy(() -> service.eliminar(9L)).isInstanceOf(ResourceNotFoundException.class);
	}
}
