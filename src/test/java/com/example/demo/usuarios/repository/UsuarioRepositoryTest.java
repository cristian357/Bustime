package com.example.demo.usuarios.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.demo.usuarios.model.Usuario;

@DataJpaTest
@ActiveProfiles("test")
class UsuarioRepositoryTest {

	@Autowired
	private UsuarioRepository repository;

	private Usuario nuevo(String correo) {
		Usuario u = new Usuario();
		u.setNombre("Ana");
		u.setCorreo(correo);
		u.setContrasena("123456");
		u.setRol("USUARIO");
		u.setEstado("ACTIVO");
		return u;
	}

	@Test
	void persisteYRecuperaUsuario() {
		Usuario guardado = repository.saveAndFlush(nuevo("ana@correo.com"));

		assertThat(guardado.getId()).isNotNull();
		repository.flush();

		Usuario encontrado = repository.findById(guardado.getId()).orElseThrow();
		assertThat(encontrado.getNombre()).isEqualTo("Ana");
		assertThat(encontrado.getCorreo()).isEqualTo("ana@correo.com");
		assertThat(encontrado.getContrasena()).isEqualTo("123456"); // se persiste; nunca se serializa
		assertThat(encontrado.getRol()).isEqualTo("USUARIO");
		assertThat(encontrado.getEstado()).isEqualTo("ACTIVO");
	}

	@Test
	void actualizaUsuario() {
		Usuario guardado = repository.saveAndFlush(nuevo("ana@correo.com"));
		guardado.setEstado("INACTIVO");
		guardado.setNombre("Ana María");
		repository.saveAndFlush(guardado);

		Usuario encontrado = repository.findById(guardado.getId()).orElseThrow();
		assertThat(encontrado.getEstado()).isEqualTo("INACTIVO");
		assertThat(encontrado.getNombre()).isEqualTo("Ana María");
	}

	@Test
	void eliminaUsuario() {
		Usuario guardado = repository.saveAndFlush(nuevo("ana@correo.com"));
		Long id = guardado.getId();

		repository.deleteById(id);
		repository.flush();

		assertThat(repository.findById(id)).isEmpty();
	}

	@Test
	void existsCorreoInOtherUsuarioSinDistinguirMayusculas() {
		Usuario guardado = repository.saveAndFlush(nuevo("Ana@Correo.com"));
		Long id = guardado.getId();

		assertThat(repository.existsCorreoInOtherUsuario("ana@correo.com", null)).isTrue();
		assertThat(repository.existsCorreoInOtherUsuario("ANA@CORREO.COM", null)).isTrue();
		assertThat(repository.existsCorreoInOtherUsuario("ana@correo.com", id)).isFalse(); // se excluye a sí mismo
		assertThat(repository.existsCorreoInOtherUsuario("ana@correo.com", id + 100)).isTrue();
		assertThat(repository.existsCorreoInOtherUsuario("otro@correo.com", null)).isFalse();
	}
}
