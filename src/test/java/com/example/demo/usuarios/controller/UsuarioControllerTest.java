package com.example.demo.usuarios.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.usuarios.dto.UsuarioPatchRequest;
import com.example.demo.usuarios.dto.UsuarioRequest;
import com.example.demo.usuarios.model.Usuario;
import com.example.demo.usuarios.service.UsuarioService;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UsuarioService service;

	private Usuario usuario() {
		// contrasena presente en la entidad; NUNCA debe salir en el JSON
		return new Usuario(1L, "Ana Gómez", "ana@correo.com", "secreto123", "ADMINISTRADOR", "ACTIVO");
	}

	private String cuerpoValido() {
		return """
				{"nombre":"Ana Gómez","correo":"ana@correo.com","contrasena":"123456",
				 "rol":"ADMINISTRADOR","estado":"ACTIVO"}""";
	}

	// ===================== GET =====================

	@Test
	void listarRetorna200SinContrasena() throws Exception {
		when(service.listar(null, null)).thenReturn(List.of(usuario()));

		mockMvc.perform(get("/api/usuarios"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].nombre").value("Ana Gómez"))
				.andExpect(jsonPath("$[0].correo").value("ana@correo.com"))
				.andExpect(jsonPath("$[0].rol").value("ADMINISTRADOR"))
				.andExpect(jsonPath("$[0].estado").value("ACTIVO"))
				.andExpect(jsonPath("$[0].contrasena").doesNotExist());
	}

	@Test
	void listarPasaFiltrosRolYEstado() throws Exception {
		when(service.listar("USUARIO", "ACTIVO")).thenReturn(List.of());

		mockMvc.perform(get("/api/usuarios").param("rol", "USUARIO").param("estado", "ACTIVO"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());

		verify(service).listar("USUARIO", "ACTIVO");
	}

	@Test
	void consultarPorIdRetorna200SinContrasena() throws Exception {
		when(service.buscarPorId(1L)).thenReturn(usuario());

		mockMvc.perform(get("/api/usuarios/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.contrasena").doesNotExist());
	}

	@Test
	void consultarInexistenteRetorna404() throws Exception {
		when(service.buscarPorId(99L)).thenThrow(new ResourceNotFoundException("Usuario no encontrado con id 99"));

		mockMvc.perform(get("/api/usuarios/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Usuario no encontrado con id 99"));
	}

	@Test
	void idNoNumericoRetorna400() throws Exception {
		mockMvc.perform(get("/api/usuarios/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void idNoValidoRetorna400() throws Exception {
		when(service.buscarPorId(-1L)).thenThrow(new BadRequestException("El ID no es valido"));

		mockMvc.perform(get("/api/usuarios/-1")).andExpect(status().isBadRequest());
	}

	// ===================== POST =====================

	@Test
	void crearConDatosValidosRetorna201ConLocation() throws Exception {
		when(service.crear(any(UsuarioRequest.class))).thenReturn(usuario());

		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(cuerpoValido()))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", containsString("/api/usuarios/1")))
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.nombre").value("Ana Gómez"))
				.andExpect(jsonPath("$.contrasena").doesNotExist());
	}

	@Test
	void crearValidaCamposObligatorios() throws Exception {
		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.fieldErrors").isArray())
				.andExpect(jsonPath("$.fieldErrors[*].field", org.hamcrest.Matchers.hasItems(
						"nombre", "correo", "contrasena", "rol", "estado")));
	}

	@Test
	void crearValidaCamposEnBlanco() throws Exception {
		String body = """
				{"nombre":"  ","correo":"no-es-correo","contrasena":"123","rol":"","estado":"OTRO"}""";

		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors").isArray());
	}

	@Test
	void crearCorreoDuplicadoRetorna400() throws Exception {
		when(service.crear(any(UsuarioRequest.class)))
				.thenThrow(new BadRequestException("Ya existe un usuario con ese correo"));

		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(cuerpoValido()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Ya existe un usuario con ese correo"));
	}

	@Test
	void crearJsonMalformadoRetorna400() throws Exception {
		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content("{no-es-json"))
				.andExpect(status().isBadRequest());
	}

	// ===================== PUT =====================

	@Test
	void reemplazarRetorna200() throws Exception {
		when(service.actualizar(eq(1L), any(UsuarioRequest.class))).thenReturn(usuario());

		mockMvc.perform(put("/api/usuarios/1").contentType(MediaType.APPLICATION_JSON).content(cuerpoValido()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.contrasena").doesNotExist());
	}

	@Test
	void reemplazarInexistenteRetorna404() throws Exception {
		when(service.actualizar(eq(99L), any(UsuarioRequest.class)))
				.thenThrow(new ResourceNotFoundException("Usuario no encontrado con id 99"));

		mockMvc.perform(put("/api/usuarios/99").contentType(MediaType.APPLICATION_JSON).content(cuerpoValido()))
				.andExpect(status().isNotFound());
	}

	@Test
	void reemplazarConDatosInvalidosRetorna400() throws Exception {
		mockMvc.perform(put("/api/usuarios/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isBadRequest());
	}

	// ===================== PATCH =====================

	@Test
	void actualizarParcialRetorna200() throws Exception {
		when(service.actualizarParcial(eq(1L), any(UsuarioPatchRequest.class))).thenReturn(usuario());

		mockMvc.perform(patch("/api/usuarios/1").contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"INACTIVO\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.contrasena").doesNotExist());
	}

	@Test
	void actualizarParcialCampoInvalidoRetorna400() throws Exception {
		mockMvc.perform(patch("/api/usuarios/1").contentType(MediaType.APPLICATION_JSON).content("{\"correo\":\"x\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void actualizarParcialInexistenteRetorna404() throws Exception {
		when(service.actualizarParcial(eq(99L), any(UsuarioPatchRequest.class)))
				.thenThrow(new ResourceNotFoundException("Usuario no encontrado con id 99"));

		mockMvc.perform(patch("/api/usuarios/99").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"X\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void respuestaDeErrorNoExponeContrasena() throws Exception {
		String body = """
				{"nombre":"","correo":"ana@correo.com","contrasena":"CLAVE_SECRETA_123",
				 "rol":"ADMINISTRADOR","estado":"ACTIVO"}""";

		mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isBadRequest())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string(
						not(containsString("CLAVE_SECRETA_123"))));
	}

	// ===================== DELETE =====================

	@Test
	void eliminarRetorna204() throws Exception {
		mockMvc.perform(delete("/api/usuarios/1"))
				.andExpect(status().isNoContent());

		verify(service).eliminar(1L);
	}

	@Test
	void eliminarInexistenteRetorna404() throws Exception {
		doThrow(new ResourceNotFoundException("Usuario no encontrado con id 99")).when(service).eliminar(99L);

		mockMvc.perform(delete("/api/usuarios/99")).andExpect(status().isNotFound());
	}

	@Test
	void eliminarIdNoValidoRetorna400() throws Exception {
		doThrow(new BadRequestException("El ID no es valido")).when(service).eliminar(anyLong());
		when(service.buscarPorId(anyLong())).thenReturn(usuario());

		// id no numérico -> 400 (mismatch); id numérico no válido lo rechaza el servicio
		mockMvc.perform(delete("/api/usuarios/abc")).andExpect(status().isBadRequest());
	}
}
