package com.example.demo.bus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.bus.model.Buses;

public interface BusRepository extends JpaRepository<Buses, Long> {

	/** Comprueba si la placa esta usada (sin distinguir mayusculas), excluyendo el bus con id dado. */
	@Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END "
			+ "FROM Buses b WHERE LOWER(b.placa) = LOWER(:placa) AND (:id IS NULL OR b.id <> :id)")
	boolean existsPlacaInOtherBus(@Param("placa") String placa, @Param("id") Long id);
}
