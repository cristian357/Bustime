package com.example.demo.usuarios;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integración HTTP -> Controller -> Service -> Repository JPA -> base de datos
 * (H2 en perfil test; la persistencia real en MySQL se verifica aparte).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UsuarioApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	private String correoUnico(String base) {
		return base + System.nanoTime() + "@correo.com";
	}

	@Test
	void crudCompletoDeUsuarios() throws Exception {
		String correo = correoUnico("ana");

		// POST
		String cuerpo = """
				{"nombre":"Ana Gómez","correo":"%s","contrasena":"123456",
				 "rol":"ADMINISTRADOR","estado":"activo"}""".formatted(correo);

		String created = mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.nombre").value("Ana Gómez"))
				.andExpect(jsonPath("$.correo").value(correo))
				.andExpect(jsonPath("$.rol").value("ADMINISTRADOR"))
				.andExpect(jsonPath("$.estado").value("ACTIVO")) // normalizado a mayúsculas
				.andExpect(jsonPath("$.contrasena").doesNotExist())
				.andReturn().getResponse().getContentAsString();

		long id = extractId(created);

		// persistido realmente en la base de datos
		Integer enDb = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM usuario WHERE id = ?", Integer.class, id);
		assertThat(enDb).isEqualTo(1);
		String contrasenaDb = jdbcTemplate.queryForObject("SELECT contrasena FROM usuario WHERE id = ?", String.class, id);
		assertThat(contrasenaDb).isEqualTo("123456");
		String correoDb = jdbcTemplate.queryForObject("SELECT correo FROM usuario WHERE id = ?", String.class, id);
		assertThat(correoDb).isEqualTo(correo);

		// GET lista
		mockMvc.perform(get("/api/usuarios").param("rol", "administrador").param("estado", "activo"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == %d)]".formatted(id)).exists());
		mockMvc.perform(get("/api/usuarios").param("rol", "USUARIO"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == %d)]".formatted(id)).doesNotExist());

		// GET one
		mockMvc.perform(get("/api/usuarios/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.correo").value(correo))
				.andExpect(jsonPath("$.contrasena").doesNotExist());

		// PATCH parcial
		mockMvc.perform(patch("/api/usuarios/" + id).contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Ana María\",\"estado\":\"INACTIVO\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Ana María"))
				.andExpect(jsonPath("$.correo").value(correo)) // no enviado, no cambia
				.andExpect(jsonPath("$.estado").value("INACTIVO"))
				.andExpect(jsonPath("$.contrasena").doesNotExist());

		String contrasenaTrasPatch = jdbcTemplate.queryForObject("SELECT contrasena FROM usuario WHERE id = ?", String.class, id);
		assertThat(contrasenaTrasPatch).isEqualTo("123456"); // no enviada, no cambia

		// PATCH contraseña
		mockMvc.perform(patch("/api/usuarios/" + id).contentType(MediaType.APPLICATION_JSON).content("{\"contrasena\":\"nuevaClave123\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.contrasena").doesNotExist());
		String contrasenaTrasPatch2 = jdbcTemplate.queryForObject("SELECT contrasena FROM usuario WHERE id = ?", String.class, id);
		assertThat(contrasenaTrasPatch2).isEqualTo("nuevaClave123");

		// PUT reemplazo completo
		String correoNuevo = correoUnico("ana.nueva");
		String reemplazo = """
				{"nombre":"Ana Reemplazada","correo":"%s","contrasena":"otraClave123",
				 "rol":"USUARIO","estado":"ACTIVO"}""".formatted(correoNuevo);
		mockMvc.perform(put("/api/usuarios/" + id).contentType(MediaType.APPLICATION_JSON).content(reemplazo))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Ana Reemplazada"))
				.andExpect(jsonPath("$.correo").value(correoNuevo))
				.andExpect(jsonPath("$.rol").value("USUARIO"))
				.andExpect(jsonPath("$.estado").value("ACTIVO"))
				.andExpect(jsonPath("$.contrasena").doesNotExist());

		// DELETE
		mockMvc.perform(delete("/api/usuarios/" + id)).andExpect(status().isNoContent());
		Integer trasBorrar = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM usuario WHERE id = ?", Integer.class, id);
		assertThat(trasBorrar).isEqualTo(0);

		// GET inexistente
		mockMvc.perform(get("/api/usuarios/" + id)).andExpect(status().isNotFound());
	}

	@Test
	void rechazaCorreoDuplicadoSinDistinguirMayusculas() throws Exception {
		String correo = correoUnico("dup");
		String cuerpo = """
				{"nombre":"A","correo":"%s","contrasena":"123456","rol":"USUARIO","estado":"ACTIVO"}""".formatted(correo);

		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
				.andExpect(status().isCreated());

		String cuerpoMayusculas = """
				{"nombre":"B","correo":"%s","contrasena":"123456","rol":"USUARIO","estado":"ACTIVO"}"""
				.formatted(correo.toUpperCase());
		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(cuerpoMayusculas))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Ya existe un usuario con ese correo"));
	}

	@Test
	void validaCamposObligatorios() throws Exception {
		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors").isArray());
	}

	@Test
	void usuarioInexistenteRetorna404YOtrasOperaciones() throws Exception {
		long id = 999999L;
		mockMvc.perform(get("/api/usuarios/" + id)).andExpect(status().isNotFound());
		mockMvc.perform(delete("/api/usuarios/" + id)).andExpect(status().isNotFound());
		mockMvc.perform(patch("/api/usuarios/" + id).contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"X\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void laContrasenaNuncaSeDevuelve() throws Exception {
		String correo = correoUnico("oculta");
		String cuerpo = """
				{"nombre":"Oculta","correo":"%s","contrasena":"CLAVE_NUNCA_EXPUESTA",
				 "rol":"USUARIO","estado":"ACTIVO"}""".formatted(correo);

		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
				.andExpect(status().isCreated())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string(
						not(containsString("CLAVE_NUNCA_EXPUESTA"))));
	}

	private static long extractId(String json) {
		String marker = "\"id\":";
		int start = json.indexOf(marker);
		if (start < 0) throw new IllegalStateException("No id en respuesta: " + json);
		int i = start + marker.length();
		int end = i;
		while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
		return Long.parseLong(json.substring(i, end));
	}
}
