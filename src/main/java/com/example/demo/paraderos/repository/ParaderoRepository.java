package com.example.demo.paraderos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.paraderos.model.Paradero;

public interface ParaderoRepository extends JpaRepository<Paradero, Long> {
}
