package com.example.demo.paraderos.model;

import java.math.BigDecimal;

import com.example.demo.rutas.model.Ruta;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Paradero (parada) asociado a una ruta.
 */
@Entity
@Table(name = "paradero")
public class Paradero {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_paradero")
	private Long idParadero;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "id_ruta", nullable = false,
			foreignKey = @ForeignKey(name = "fk_paradero_ruta"))
	@JsonIgnore
	private Ruta ruta;

	@Column(nullable = false)
	private Integer orden;

	@Column(name = "nombre_paradero", nullable = false, length = 100)
	private String nombreParadero;

	@Column(nullable = false, length = 150)
	private String ubicacion;

	@Column(precision = 10, scale = 8)
	private BigDecimal latitud;

	@Column(precision = 11, scale = 8)
	private BigDecimal longitud;

	public Paradero() {
	}

	public Long getIdParadero() {
		return idParadero;
	}

	public void setIdParadero(Long idParadero) {
		this.idParadero = idParadero;
	}

	@JsonIgnore
	public Ruta getRuta() {
		return ruta;
	}

	@JsonIgnore
	public void setRuta(Ruta ruta) {
		this.ruta = ruta;
	}

	/** Contrato JSON: id de la ruta asociada. */
	@JsonProperty("idRuta")
	public Long getIdRuta() {
		return ruta == null ? null : ruta.getId();
	}

	public Integer getOrden() {
		return orden;
	}

	public void setOrden(Integer orden) {
		this.orden = orden;
	}

	public String getNombreParadero() {
		return nombreParadero;
	}

	public void setNombreParadero(String nombreParadero) {
		this.nombreParadero = nombreParadero;
	}

	public String getUbicacion() {
		return ubicacion;
	}

	public void setUbicacion(String ubicacion) {
		this.ubicacion = ubicacion;
	}

	public BigDecimal getLatitud() {
		return latitud;
	}

	public void setLatitud(BigDecimal latitud) {
		this.latitud = latitud;
	}

	public BigDecimal getLongitud() {
		return longitud;
	}

	public void setLongitud(BigDecimal longitud) {
		this.longitud = longitud;
	}
}
