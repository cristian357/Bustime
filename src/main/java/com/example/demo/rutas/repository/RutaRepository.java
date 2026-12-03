package com.example.demo.rutas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.rutas.model.Ruta;

public interface RutaRepository extends JpaRepository<Ruta, Long> {
}
