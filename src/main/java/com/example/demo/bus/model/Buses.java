package com.example.demo.bus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Vehiculo (bus) de la flota.
 */
@Entity
@Table(name = "buses")
public class Buses {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 20)
	private String placa;

	@Column(name = "numero_interno", nullable = false, length = 50)
	private String numeroInterno;

	@Column(nullable = false, length = 100)
	private String empresa;

	@Column(nullable = false)
	private Integer capacidad;

	@Column(nullable = false, length = 30)
	private String estado;

	public Buses() {
	}

	public Buses(Long id, String placa, String numeroInterno,
			String empresa, Integer capacidad, String estado) {
		this.id = id;
		this.placa = placa;
		this.numeroInterno = numeroInterno;
		this.empresa = empresa;
		this.capacidad = capacidad;
		this.estado = estado;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getPlaca() {
		return placa;
	}

	public void setPlaca(String placa) {
		this.placa = placa;
	}

	public String getNumeroInterno() {
		return numeroInterno;
	}

	public void setNumeroInterno(String numeroInterno) {
		this.numeroInterno = numeroInterno;
	}

	public String getEmpresa() {
		return empresa;
	}

	public void setEmpresa(String empresa) {
		this.empresa = empresa;
	}

	public Integer getCapacidad() {
		return capacidad;
	}

	public void setCapacidad(Integer capacidad) {
		this.capacidad = capacidad;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

}
