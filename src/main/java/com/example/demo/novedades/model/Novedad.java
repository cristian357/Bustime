package com.example.demo.novedades.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Novedad relacionada con una ruta.
 */
@Entity
@Table(name = "novedad")
public class Novedad {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String titulo;

	@Column(nullable = false, length = 1000)
	private String descripcion;

	@Column(name = "numero_ruta", nullable = false, length = 20)
	private String numeroRuta;

	@Column(nullable = false)
	private LocalDate fecha;

	@Column(nullable = false, length = 20)
	private String estado;

	public Novedad() {
	}

	public Novedad(Long id, String titulo, String descripcion,
			String numeroRuta, LocalDate fecha, String estado) {
		this.id = id;
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.numeroRuta = numeroRuta;
		this.fecha = fecha;
		this.estado = estado;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getNumeroRuta() {
		return numeroRuta;
	}

	public void setNumeroRuta(String numeroRuta) {
		this.numeroRuta = numeroRuta;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
}
