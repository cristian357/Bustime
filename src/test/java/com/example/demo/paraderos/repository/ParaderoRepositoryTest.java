package com.example.demo.paraderos.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.demo.paraderos.model.Paradero;
import com.example.demo.rutas.model.Ruta;
import com.example.demo.rutas.repository.RutaRepository;

@DataJpaTest
@ActiveProfiles("test")
class ParaderoRepositoryTest {

	@Autowired
	private ParaderoRepository paraderoRepository;

	@Autowired
	private RutaRepository rutaRepository;

	@Test
	void persisteParaderoConRelacionARuta() {
		Ruta ruta = rutaRepository.save(new Ruta(null, "1", "BASA", "A", "B", "Activa"));

		Paradero p = new Paradero();
		p.setRuta(ruta);
		p.setOrden(1);
		p.setNombreParadero("Paradero Centro");
		p.setUbicacion("Calle 1");
		p.setLatitud(new BigDecimal("4.60971000"));
		p.setLongitud(new BigDecimal("-74.08175000"));

		Paradero saved = paraderoRepository.saveAndFlush(p);

		assertThat(saved.getIdParadero()).isNotNull();
		Paradero found = paraderoRepository.findById(saved.getIdParadero()).orElseThrow();
		assertThat(found.getIdRuta()).isEqualTo(ruta.getId());
		assertThat(found.getLatitud()).isEqualByComparingTo("4.60971000");
	}

	@Test
	void noPermiteParaderoSinRuta() {
		Paradero p = new Paradero();
		p.setOrden(1);
		p.setNombreParadero("X");
		p.setUbicacion("Y");

		assertThatThrownBy(() -> paraderoRepository.saveAndFlush(p))
				.isInstanceOf(Exception.class);
	}
}
