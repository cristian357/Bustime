package com.example.demo.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.usuarios.dto.UsuarioPatchRequest;
import com.example.demo.usuarios.dto.UsuarioRequest;
import com.example.demo.usuarios.model.Usuario;
import com.example.demo.usuarios.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

	@Mock
	private UsuarioRepository repository;

	@InjectMocks
	private UsuarioService service;

	private UsuarioRequest request() {
		return new UsuarioRequest("Ana Gómez", "ana@correo.com", "123456", "ADMINISTRADOR", "ACTIVO");
	}

	private Usuario existente() {
		return new Usuario(1L, "Ana Gómez", "ana@correo.com", "123456", "ADMINISTRADOR", "ACTIVO");
	}

	private void repoSaveDevuelveArgumento() {
		when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
	}

	// ===================== Crear =====================

	@Test
	void crearConDatosValidosPersiste() {
		repoSaveDevuelveArgumento();

		Usuario creado = service.crear(request());

		assertThat(creado.getNombre()).isEqualTo("Ana Gómez");
		assertThat(creado.getCorreo()).isEqualTo("ana@correo.com");
		assertThat(creado.getContrasena()).isEqualTo("123456");
		assertThat(creado.getRol()).isEqualTo("ADMINISTRADOR");
		assertThat(creado.getEstado()).isEqualTo("ACTIVO");
		verify(repository).existsCorreoInOtherUsuario("ana@correo.com", null);
	}

	@Test
	void crearRecortaEspaciosYNormalizaEstadoEnMayusculas() {
		repoSaveDevuelveArgumento();

		Usuario creado = service.crear(new UsuarioRequest("  Ana  ", " ana@correo.com ", "123456", " USUARIO ", " activo "));

		assertThat(creado.getNombre()).isEqualTo("Ana");
		assertThat(creado.getCorreo()).isEqualTo("ana@correo.com");
		assertThat(creado.getRol()).isEqualTo("USUARIO");
		assertThat(creado.getEstado()).isEqualTo("ACTIVO");
	}

	@Test
	void crearNombreVacioFalla() {
		assertThatThrownBy(() -> service.crear(new UsuarioRequest("  ", "ana@correo.com", "123456", "USUARIO", "ACTIVO")))
				.isInstanceOf(BadRequestException.class).hasMessage("El nombre es obligatorio");
		verify(repository, never()).save(any());
	}

	@Test
	void crearNombreNuloFalla() {
		assertThatThrownBy(() -> service.crear(new UsuarioRequest(null, "ana@correo.com", "123456", "USUARIO", "ACTIVO")))
				.isInstanceOf(BadRequestException.class).hasMessage("El nombre es obligatorio");
	}

	@Test
	void crearCorreoInvalidoFalla() {
		for (String correo : List.of("", "no-es-correo", "ana@", "@correo.com", "ana@correo", "ana correo@x.com")) {
			assertThatThrownBy(() -> service.crear(new UsuarioRequest("Ana", correo, "123456", "USUARIO", "ACTIVO")))
					.isInstanceOf(BadRequestException.class)
					.hasMessage("El correo es obligatorio y debe tener un formato válido");
		}
	}

	@Test
	void crearContrasenaCortaFalla() {
		assertThatThrownBy(() -> service.crear(new UsuarioRequest("Ana", "ana@correo.com", "12345", "USUARIO", "ACTIVO")))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("La contraseña es obligatoria y debe tener mínimo 6 caracteres");
	}

	@Test
	void crearContrasenaNulaFalla() {
		assertThatThrownBy(() -> service.crear(new UsuarioRequest("Ana", "ana@correo.com", null, "USUARIO", "ACTIVO")))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("La contraseña es obligatoria y debe tener mínimo 6 caracteres");
	}

	@Test
	void crearRolVacioFalla() {
		assertThatThrownBy(() -> service.crear(new UsuarioRequest("Ana", "ana@correo.com", "123456", " ", "ACTIVO")))
				.isInstanceOf(BadRequestException.class).hasMessage("El rol es obligatorio");
	}

	@Test
	void crearEstadoInvalidoFalla() {
		for (String estado : List.of("", "ACTIVOX", "BLOQUEADO", "activox")) {
			assertThatThrownBy(() -> service.crear(new UsuarioRequest("Ana", "ana@correo.com", "123456", "USUARIO", estado)))
					.isInstanceOf(BadRequestException.class)
					.hasMessage("El estado es obligatorio y debe ser ACTIVO o INACTIVO");
		}
	}

	@Test
	void crearEstadoSinDistinguirMayusculas() {
		repoSaveDevuelveArgumento();

		Usuario creado = service.crear(new UsuarioRequest("Ana", "ana@correo.com", "123456", "USUARIO", "inactivo"));

		assertThat(creado.getEstado()).isEqualTo("INACTIVO");
	}

	@Test
	void crearCorreoDuplicadoFalla() {
		when(repository.existsCorreoInOtherUsuario(anyString(), isNull())).thenReturn(true);

		assertThatThrownBy(() -> service.crear(request()))
				.isInstanceOf(BadRequestException.class).hasMessage("Ya existe un usuario con ese correo");
		verify(repository, never()).save(any());
	}

	// ===================== Listar / consultar =====================

	@Test
	void listarSinFiltrosDevuelveTodos() {
		Usuario otro = new Usuario(2L, "Carlos", "carlos@correo.com", "abcdef", "USUARIO", "INACTIVO");
		when(repository.findAll()).thenReturn(List.of(existente(), otro));

		assertThat(service.listar(null, null)).hasSize(2);
		assertThat(service.listar("", " ")).hasSize(2);
	}

	@Test
	void listarFiltraRolYEstadoSinDistinguirMayusculas() {
		Usuario otro = new Usuario(2L, "Carlos", "carlos@correo.com", "abcdef", "USUARIO", "INACTIVO");
		when(repository.findAll()).thenReturn(List.of(existente(), otro));

		assertThat(service.listar("administrador", null)).hasSize(1);
		assertThat(service.listar("ADMINISTRADOR", "activo")).hasSize(1);
		assertThat(service.listar("USUARIO", "INACTIVO")).hasSize(1);
		assertThat(service.listar("USUARIO", "ACTIVO")).isEmpty();
	}

	@Test
	void buscarPorIdExistente() {
		when(repository.findById(1L)).thenReturn(Optional.of(existente()));

		assertThat(service.buscarPorId(1L).getCorreo()).isEqualTo("ana@correo.com");
	}

	@Test
	void buscarPorIdInexistenteFalla404() {
		when(repository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.buscarPorId(99L))
				.isInstanceOf(ResourceNotFoundException.class).hasMessage("Usuario no encontrado con id 99");
	}

	@Test
	void idNoValidoFalla() {
		for (Long id : List.of(0L, -1L, -100L)) {
			assertThatThrownBy(() -> service.buscarPorId(id)).isInstanceOf(BadRequestException.class);
			assertThatThrownBy(() -> service.eliminar(id)).isInstanceOf(BadRequestException.class);
		}
	}

	// ===================== Reemplazar (PUT) =====================

	@Test
	void actualizarReemplazaTodosLosCampos() {
		Usuario usuario = existente();
		when(repository.findById(1L)).thenReturn(Optional.of(usuario));
		repoSaveDevuelveArgumento();

		UsuarioRequest datos = new UsuarioRequest("Ana María", "ana.maria@correo.com", "nuevaClave123", "USUARIO", "inactivo");
		Usuario resultado = service.actualizar(1L, datos);

		assertThat(resultado.getNombre()).isEqualTo("Ana María");
		assertThat(resultado.getCorreo()).isEqualTo("ana.maria@correo.com");
		assertThat(resultado.getContrasena()).isEqualTo("nuevaClave123");
		assertThat(resultado.getRol()).isEqualTo("USUARIO");
		assertThat(resultado.getEstado()).isEqualTo("INACTIVO");
		verify(repository).existsCorreoInOtherUsuario("ana.maria@correo.com", 1L);
	}

	@Test
	void actualizarInexistenteFalla() {
		when(repository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.actualizar(99L, request())).isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void actualizarCorreoDuplicadoExcluyePropioId() {
		when(repository.findById(1L)).thenReturn(Optional.of(existente()));
		when(repository.existsCorreoInOtherUsuario(anyString(), eq(1L))).thenReturn(true);

		assertThatThrownBy(() -> service.actualizar(1L, request()))
				.isInstanceOf(BadRequestException.class).hasMessage("Ya existe un usuario con ese correo");
	}

	@Test
	void actualizarCorreoIgualNoFallaPorSiMismo() {
		Usuario usuario = existente();
		when(repository.findById(1L)).thenReturn(Optional.of(usuario));
		when(repository.existsCorreoInOtherUsuario("ana@correo.com", 1L)).thenReturn(false);
		repoSaveDevuelveArgumento();

		service.actualizar(1L, request()); // no lanza
	}

	// ===================== Parcial (PATCH) =====================

	@Test
	void patchActualizaSoloCamposEnviados() {
		Usuario usuario = existente();
		when(repository.findById(1L)).thenReturn(Optional.of(usuario));
		repoSaveDevuelveArgumento();

		Usuario resultado = service.actualizarParcial(1L,
				new UsuarioPatchRequest(null, null, null, null, "inactivo"));

		assertThat(resultado.getEstado()).isEqualTo("INACTIVO");
		assertThat(resultado.getNombre()).isEqualTo("Ana Gómez");
		assertThat(resultado.getCorreo()).isEqualTo("ana@correo.com");
		assertThat(resultado.getContrasena()).isEqualTo("123456");
		assertThat(resultado.getRol()).isEqualTo("ADMINISTRADOR");
	}

	@Test
	void patchNullNoModificaNada() {
		Usuario usuario = existente();
		when(repository.findById(1L)).thenReturn(Optional.of(usuario));
		repoSaveDevuelveArgumento();

		Usuario resultado = service.actualizarParcial(1L, new UsuarioPatchRequest(null, null, null, null, null));

		assertThat(resultado.getNombre()).isEqualTo("Ana Gómez");
		assertThat(resultado.getCorreo()).isEqualTo("ana@correo.com");
		assertThat(resultado.getEstado()).isEqualTo("ACTIVO");
		verify(repository, never()).existsCorreoInOtherUsuario(anyString(), anyLong());
	}

	@Test
	void patchContrasenaSoloSeCambiaSiSeEnvia() {
		Usuario usuario = existente();
		when(repository.findById(1L)).thenReturn(Optional.of(usuario));
		repoSaveDevuelveArgumento();

		service.actualizarParcial(1L, new UsuarioPatchRequest("Ana", null, null, null, null));
		assertThat(usuario.getContrasena()).isEqualTo("123456");
	}

	@Test
	void patchContrasenaProporcionadaSeActualiza() {
		Usuario usuario = existente();
		when(repository.findById(1L)).thenReturn(Optional.of(usuario));
		repoSaveDevuelveArgumento();

		Usuario resultado = service.actualizarParcial(1L,
				new UsuarioPatchRequest(null, null, "nuevaClave123", null, null));

		assertThat(resultado.getContrasena()).isEqualTo("nuevaClave123");
	}

	@Test
	void patchCampoProporcionadoSeValida() {
		// Cada llamada parte de un usuario intacto (en producción la transacción
		// revierte los cambios si la validación lanza).
		when(repository.findById(1L)).thenAnswer(inv -> Optional.of(existente()));

		assertThatThrownBy(() -> service.actualizarParcial(1L, new UsuarioPatchRequest(" ", null, null, null, null)))
				.isInstanceOf(BadRequestException.class).hasMessage("El nombre es obligatorio");
		assertThatThrownBy(() -> service.actualizarParcial(1L, new UsuarioPatchRequest(null, "x", null, null, null)))
				.isInstanceOf(BadRequestException.class);
		assertThatThrownBy(() -> service.actualizarParcial(1L, new UsuarioPatchRequest(null, null, "123", null, null)))
				.isInstanceOf(BadRequestException.class);
		assertThatThrownBy(() -> service.actualizarParcial(1L, new UsuarioPatchRequest(null, null, null, "", null)))
				.isInstanceOf(BadRequestException.class).hasMessage("El rol es obligatorio");
		assertThatThrownBy(() -> service.actualizarParcial(1L, new UsuarioPatchRequest(null, null, null, null, "X")))
				.isInstanceOf(BadRequestException.class);
	}

	@Test
	void patchCorreoEnviadoVerificaUnicidadExcluyendoPropioId() {
		Usuario usuario = existente();
		when(repository.findById(1L)).thenReturn(Optional.of(usuario));
		when(repository.existsCorreoInOtherUsuario("nuevo@correo.com", 1L)).thenReturn(true);

		assertThatThrownBy(() -> service.actualizarParcial(1L, new UsuarioPatchRequest(null, "nuevo@correo.com", null, null, null)))
				.isInstanceOf(BadRequestException.class).hasMessage("Ya existe un usuario con ese correo");
	}

	@Test
	void patchInexistenteFalla() {
		when(repository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.actualizarParcial(99L, new UsuarioPatchRequest(null, null, null, null, null)))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	// ===================== Eliminar =====================

	@Test
	void eliminarExistente() {
		when(repository.existsById(1L)).thenReturn(true);

		service.eliminar(1L);

		verify(repository).deleteById(1L);
	}

	@Test
	void eliminarInexistenteFalla() {
		when(repository.existsById(99L)).thenReturn(false);

		assertThatThrownBy(() -> service.eliminar(99L)).isInstanceOf(ResourceNotFoundException.class);
		verify(repository, never()).deleteById(any());
	}
}
