package com.bustime.bus.model;

public class Buses {

    private Long id;
    private String placa;
    private String numeroInterno;
    private String empresa;
    private Integer capacidad;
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
