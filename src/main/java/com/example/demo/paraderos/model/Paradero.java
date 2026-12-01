package com.example.demo.paraderos.model;


import jakarta.persistence.*;

@Entity
@Table(name = "paradero")
public class Paradero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paradero")
    private Long idParadero;

    @Column(name = "id_ruta", nullable = false)
    private Long idRuta; // esto lo saco de la parte de castro

    @Column(nullable = false)
    private Integer orden;

    @Column(name = "nombre_paradero", nullable = false, length = 100)
    private String nombreParadero;

    @Column(nullable = false, length = 150)
    private String ubicacion;

    @Column(precision = 10, scale = 8)
    private Double latitud;

    @Column(precision = 11, scale = 8)
    private Double longitud;

    public Paradero() {}


    // get y set de idParadero
	public Long getIdParadero() {
		return idParadero;
	}

	public void setIdParadero(Long idParadero) {
		this.idParadero = idParadero;
	}
	// get y set de orden
	public Integer getOrden() {
		return orden;
	}

	public void setOrden(Integer orden) {
		this.orden = orden;
	}
	// get y set Id Ruta 
	// deveria con sultar en la parte de castro para saber si exite el id de ruta y 
	// si no exite mostra un error
	public Long getIdRuta() {
		return idRuta;
	}

	public void setIdRuta(Long idRuta) {
		this.idRuta = idRuta;
	}
    //get y set Nombre paradero
	public String getNombreParadero() {
		return nombreParadero;
	}

	public void setNombreParadero(String nombreParadero) {
		this.nombreParadero = nombreParadero;
	}
	//get y set de ubicacion
	public String getUbicacion() {
		return ubicacion;
	}

	public void setUbicacion(String ubicacion) {
		this.ubicacion = ubicacion;
	}
	// get y set de latitud

	public Double getLatitud() {
		return latitud;
	}

	public void setLatitud(Double latitud) {
		this.latitud = latitud;
	}
	// get y set  longitu
	public Double getLongitud() {
		return longitud;
	}

	public void setLongitud(Double longitud) {
		this.longitud = longitud;
	}

}
