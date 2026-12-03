package com.example.demo.novedades.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.novedades.model.Novedad;

public interface NovedadRepository extends JpaRepository<Novedad, Long> {
}
