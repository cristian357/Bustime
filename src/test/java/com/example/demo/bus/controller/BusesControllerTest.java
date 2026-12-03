package com.example.demo.bus.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.bus.dto.BusPatchRequest;
import com.example.demo.bus.dto.BusRequest;
import com.example.demo.bus.model.Buses;
import com.example.demo.bus.service.BusService;
import com.example.demo.common.exception.ResourceNotFoundException;

@WebMvcTest(BusesController.class)
class BusesControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private BusService service;

	private Buses bus() {
		return new Buses(1L, "ABC123", "01", "Transmilenio", 80, "Activa");
	}

	@Test
	void listarRetorna200() throws Exception {
		when(service.listar(null)).thenReturn(List.of(bus()));

		mockMvc.perform(get("/api/buses"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].placa").value("ABC123"));
	}

	@Test
	void consultarExistenteRetorna200() throws Exception {
		when(service.buscarPorId(1L)).thenReturn(Optional.of(bus()));

		mockMvc.perform(get("/api/buses/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.capacidad").value(80));
	}

	@Test
	void consultarInexistenteRetorna404() throws Exception {
		when(service.buscarPorId(99L)).thenThrow(new ResourceNotFoundException("Vehiculo no encontrado"));

		mockMvc.perform(get("/api/buses/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Vehiculo no encontrado"));
	}

	@Test
	void idNoNumericoRetorna400() throws Exception {
		mockMvc.perform(get("/api/buses/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void crearConDatosValidosRetorna201() throws Exception {
		when(service.crear(any(BusRequest.class))).thenReturn(bus());

		mockMvc.perform(post("/api/buses")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"placa":"ABC123","numeroInterno":"01","empresa":"Transmilenio",
								 "capacidad":80,"estado":"Activa"}"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void crearConDatosInvalidosRetorna400ConErroresDeCampo() throws Exception {
		mockMvc.perform(post("/api/buses")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"placa":"","numeroInterno":"","empresa":"","capacidad":0,"estado":""}"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.fieldErrors").isArray())
				.andExpect(jsonPath("$.fieldErrors.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(4)));
	}

	@Test
	void crearConJsonMalformadoRetorna400() throws Exception {
		mockMvc.perform(post("/api/buses")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{ no-es-json "))
				.andExpect(status().isBadRequest());
	}

	@Test
	void crearSinCuerpoRetorna400() throws Exception {
		mockMvc.perform(post("/api/buses").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}

	@Test
	void actualizarRetorna200() throws Exception {
		when(service.actualizar(eq(1L), any(BusRequest.class))).thenReturn(bus());

		mockMvc.perform(put("/api/buses/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"placa":"ABC123","numeroInterno":"01","empresa":"Transmilenio",
								 "capacidad":80,"estado":"Activa"}"""))
				.andExpect(status().isOk());
	}

	@Test
	void patchRetorna200() throws Exception {
		when(service.actualizarParcial(eq(1L), any(BusPatchRequest.class))).thenReturn(bus());

		mockMvc.perform(patch("/api/buses/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"capacidad\":100}"))
				.andExpect(status().isOk());
	}

	@Test
	void patchConCapacidadInvalidaRetorna400() throws Exception {
		mockMvc.perform(patch("/api/buses/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"capacidad\":-5}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void eliminarRetorna204() throws Exception {
		mockMvc.perform(delete("/api/buses/1"))
				.andExpect(status().isNoContent());
	}
}
