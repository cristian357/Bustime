package com.example.demo.rutas.model;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.paraderos.model.Paradero;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Ruta de transporte.
 */
@Entity
@Table(name = "ruta")
public class Ruta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "numero_ruta", nullable = false, length = 20)
	private String numeroRuta;

	@Column(nullable = false, length = 100)
	private String empresa;

	@Column(nullable = false, length = 150)
	private String origen;

	@Column(nullable = false, length = 150)
	private String destino;

	@Column(nullable = false, length = 20)
	private String estado;

	@OneToMany(mappedBy = "ruta", fetch = FetchType.LAZY)
	@JsonIgnore
	private List<Paradero> paraderos = new ArrayList<>();

	public Ruta() {
	}

	public Ruta(Long id, String numeroRuta, String empresa,
			String origen, String destino, String estado) {
		this.id = id;
		this.numeroRuta = numeroRuta;
		this.empresa = empresa;
		this.origen = origen;
		this.destino = destino;
		this.estado = estado;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNumeroRuta() {
		return numeroRuta;
	}

	public void setNumeroRuta(String numeroRuta) {
		this.numeroRuta = numeroRuta;
	}

	public String getEmpresa() {
		return empresa;
	}

	public void setEmpresa(String empresa) {
		this.empresa = empresa;
	}

	public String getOrigen() {
		return origen;
	}

	public void setOrigen(String origen) {
		this.origen = origen;
	}

	public String getDestino() {
		return destino;
	}

	public void setDestino(String destino) {
		this.destino = destino;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	@JsonIgnore
	public List<Paradero> getParaderos() {
		return paraderos;
	}

	public void setParaderos(List<Paradero> paraderos) {
		this.paraderos = paraderos;
	}
}
