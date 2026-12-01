package com.example.demo.novedades.model;

public class Novedad {

    private Long id;
    private String titulo;
    private String descripcion;
    private String numeroRuta;
    private String fecha;
    private String estado;

    public Novedad() {
    }

    public Novedad(Long id, String titulo, String descripcion,
                   String numeroRuta, String fecha, String estado) {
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

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}