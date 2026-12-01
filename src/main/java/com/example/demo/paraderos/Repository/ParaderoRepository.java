package com.example.demo.paraderos.Repository;

import com.example.demo.paraderos.model.Paradero;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ParaderoRepository extends JpaRepository<Paradero,Long> {
	List<Paradero> findByIdParadero(Long idParadero);
}
