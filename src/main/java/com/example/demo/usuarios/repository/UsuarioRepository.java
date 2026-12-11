package com.example.demo.usuarios.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.usuarios.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	/**
	 * Comprueba si el correo ya está usado (sin distinguir mayúsculas/minúsculas),
	 * excluyendo el usuario con id dado (idExcluido null = no excluir ninguno).
	 */
	@Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END "
			+ "FROM Usuario u WHERE LOWER(u.correo) = LOWER(:correo) AND (:id IS NULL OR u.id <> :id)")
	boolean existsCorreoInOtherUsuario(@Param("correo") String correo, @Param("id") Long id);
}
