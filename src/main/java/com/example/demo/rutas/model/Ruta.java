
package com.example.demo.rutas.model;

public class Ruta {

    private Long id;
    private String numeroRuta;
    private String empresa;
    private String origen;
    private String destino;
    private String estado;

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
}
