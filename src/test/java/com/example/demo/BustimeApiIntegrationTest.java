package com.example.demo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prueba de integracion de extremo a extremo: HTTP -> Controller -> Service ->
 * Repository -> base de datos (H2), con respuestas de error homogeneas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BustimeApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	// ---------- Buses ----------

	@Test
	void crudCompletoDeBuses() throws Exception {
		// POST
		String created = mockMvc.perform(post("/api/buses")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"placa":"XYZ987","numeroInterno":"42","empresa":"Transmilenio",
								 "capacidad":70,"estado":"Activa"}"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.placa").value("XYZ987"))
				.andReturn().getResponse().getContentAsString();

		long id = extractId(created);

		// GET by id
		mockMvc.perform(get("/api/buses/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.numeroInterno").value("42"));

		// GET list
		mockMvc.perform(get("/api/buses"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());

		// GET list filtered
		mockMvc.perform(get("/api/buses").param("empresa", "transmilenio"))
				.andExpect(status().isOk());

		// PUT
		mockMvc.perform(put("/api/buses/" + id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"placa":"XYZ987","numeroInterno":"43","empresa":"Transmilenio",
								 "capacidad":75,"estado":"Activa"}"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.numeroInterno").value("43"));

		// PATCH
		mockMvc.perform(patch("/api/buses/" + id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"capacidad\":90}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.capacidad").value(90));

		// DELETE
		mockMvc.perform(delete("/api/buses/" + id)).andExpect(status().isNoContent());

		// GET after delete -> 404 con cuerpo homogeneo
		mockMvc.perform(get("/api/buses/" + id))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").exists());
	}

	@Test
	void placaDuplicadaRetorna400() throws Exception {
		String body = """
				{"placa":"DUP001","numeroInterno":"1","empresa":"X","capacidad":10,"estado":"Activa"}""";
		mockMvc.perform(post("/api/buses").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/buses").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("La placa ya esta registrada"));
	}

	// ---------- Rutas + Paraderos (relacion @ManyToOne) ----------

	@Test
	void crearRutaYParaderoAsociado() throws Exception {
		String rutaBody = """
				{"numeroRuta":"1","empresa":"BASA","origen":"A","destino":"B","estado":"Activa"}""";
		String rutaCreated = mockMvc.perform(post("/api/rutas")
						.contentType(MediaType.APPLICATION_JSON).content(rutaBody))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		long rutaId = extractId(rutaCreated);

		// Paradero referenciando ruta existente
		mockMvc.perform(post("/api/paraderos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"idRuta":%d,"orden":1,"nombreParadero":"Centro","ubicacion":"Cra 1",
								 "latitud":4.6,"longitud":-74.0}""".formatted(rutaId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.idRuta").value((int) rutaId))
				.andExpect(jsonPath("$.nombreParadero").value("Centro"));

		// Paradero referenciando ruta inexistente -> 400
		mockMvc.perform(post("/api/paraderos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"idRuta":99999,"orden":1,"nombreParadero":"X","ubicacion":"Y"}"""))
				.andExpect(status().isBadRequest());

		// No se puede eliminar una ruta con paraderos -> 409
		mockMvc.perform(delete("/api/rutas/" + rutaId))
				.andExpect(status().isConflict());
	}

	@Test
	void novedadCrud() throws Exception {
		String body = """
				{"titulo":"Cierre","descripcion":"Via cerrada","numeroRuta":"1",
				 "fecha":"2026-12-03","estado":"Activa"}""";
		String created = mockMvc.perform(post("/api/novedades")
						.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.fecha").value("2026-12-03"))
				.andReturn().getResponse().getContentAsString();
		long id = extractId(created);

		mockMvc.perform(patch("/api/novedades/" + id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"Finalizada\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("Finalizada"));

		mockMvc.perform(delete("/api/novedades/" + id)).andExpect(status().isNoContent());
		mockMvc.perform(get("/api/novedades/" + id)).andExpect(status().isNotFound());
	}

	// ---------- Errores transversales ----------

	@Test
	void rutaInexistenteRetorna404() throws Exception {
		mockMvc.perform(get("/api/no-existe"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void recursoNoEncontradoRetorna404() throws Exception {
		mockMvc.perform(get("/api/buses/123456")).andExpect(status().isNotFound());
		mockMvc.perform(get("/api/rutas/123456")).andExpect(status().isNotFound());
		mockMvc.perform(get("/api/novedades/123456")).andExpect(status().isNotFound());
		mockMvc.perform(get("/api/paraderos/123456")).andExpect(status().isNotFound());
	}

	@Test
	void validacionRetorna400ConDetalleDeCampos() throws Exception {
		mockMvc.perform(post("/api/buses")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"placa\":\"\",\"capacidad\":-1}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors").isArray())
				.andExpect(jsonPath("$.fieldErrors.length()").value(org.hamcrest.Matchers.greaterThan(0)));
	}

	@Test
	void contenidoNoSoportadoRetorna415() throws Exception {
		mockMvc.perform(post("/api/buses").contentType(MediaType.TEXT_PLAIN).content("hola"))
				.andExpect(status().isUnsupportedMediaType())
				.andExpect(jsonPath("$.status").value(415));
	}

	@Test
	void metodoNoSoportadoRetorna405() throws Exception {
		mockMvc.perform(put("/api/buses").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isMethodNotAllowed());
	}

	private long extractId(String json) {
		// id simple en JSON plano de respuesta
		String key = json.contains("\"idParadero\"") ? "\"idParadero\":" : "\"id\":";
		int i = json.indexOf(key) + key.length();
		int j = i;
		while (j < json.length() && (Character.isDigit(json.charAt(j)))) {
			j++;
		}
		return Long.parseLong(json.substring(i, j));
	}
}
