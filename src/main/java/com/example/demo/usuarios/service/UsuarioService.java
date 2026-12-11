package com.example.demo.usuarios.service;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.usuarios.dto.UsuarioPatchRequest;
import com.example.demo.usuarios.dto.UsuarioRequest;
import com.example.demo.usuarios.model.Usuario;
import com.example.demo.usuarios.repository.UsuarioRepository;

/**
 * Lógica de negocio del módulo de usuarios.
 */
@Service
@Transactional(readOnly = true)
public class UsuarioService {

	/** Mismo formato de correo validado por el módulo original. */
	private static final Pattern CORREO_VALIDO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	public static final String ESTADO_ACTIVO = "ACTIVO";
	public static final String ESTADO_INACTIVO = "INACTIVO";

	private final UsuarioRepository repository;

	public UsuarioService(UsuarioRepository repository) {
		this.repository = repository;
	}

	public List<Usuario> listar(String rol, String estado) {
		List<Usuario> todos = repository.findAll();
		return todos.stream()
				.filter(u -> rol == null || rol.isBlank() || equalsIgnoreCase(u.getRol(), rol.trim()))
				.filter(u -> estado == null || estado.isBlank() || equalsIgnoreCase(u.getEstado(), estado.trim()))
				.toList();
	}

	public Usuario buscarPorId(Long id) {
		validarId(id);
		return repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));
	}

	@Transactional
	public Usuario crear(UsuarioRequest request) {
		Usuario usuario = new Usuario();
		usuario.setNombre(trim(request.nombre()));
		usuario.setCorreo(trim(request.correo()));
		usuario.setContrasena(request.contrasena());
		usuario.setRol(trim(request.rol()));
		usuario.setEstado(normalizarEstado(request.estado()));

		requireValid(usuario);
		correoDuplicado(usuario.getCorreo(), null);

		return repository.save(usuario);
	}

	@Transactional
	public Usuario actualizar(Long id, UsuarioRequest request) {
		validarId(id);
		Usuario usuario = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));

		usuario.setNombre(trim(request.nombre()));
		usuario.setCorreo(trim(request.correo()));
		usuario.setContrasena(request.contrasena());
		usuario.setRol(trim(request.rol()));
		usuario.setEstado(normalizarEstado(request.estado()));

		requireValid(usuario);
		correoDuplicado(usuario.getCorreo(), id);

		return repository.save(usuario);
	}

	@Transactional
	public Usuario actualizarParcial(Long id, UsuarioPatchRequest request) {
		validarId(id);
		Usuario usuario = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));

		boolean correoEnviado = request.correo() != null;

		if (request.nombre() != null) usuario.setNombre(trim(request.nombre()));
		if (correoEnviado) usuario.setCorreo(trim(request.correo()));
		if (request.contrasena() != null) usuario.setContrasena(request.contrasena());
		if (request.rol() != null) usuario.setRol(trim(request.rol()));
		if (request.estado() != null) usuario.setEstado(normalizarEstado(request.estado()));

		requireValid(usuario);
		// Verificar unicidad si el correo viene en la petición (siempre que no
		// colisione con OTRO usuario; el propio id se excluye).
		if (correoEnviado) {
			correoDuplicado(usuario.getCorreo(), id);
		}

		return repository.save(usuario);
	}

	@Transactional
	public void eliminar(Long id) {
		validarId(id);
		if (!repository.existsById(id)) {
			throw new ResourceNotFoundException("Usuario no encontrado con id " + id);
		}
		repository.deleteById(id);
	}

	// ===================== Validación =====================

	private void requireValid(Usuario u) {
		if (isBlank(u.getNombre())) {
			throw new BadRequestException("El nombre es obligatorio");
		}
		if (isBlank(u.getCorreo()) || !CORREO_VALIDO.matcher(u.getCorreo()).matches()) {
			throw new BadRequestException("El correo es obligatorio y debe tener un formato válido");
		}
		if (isBlank(u.getContrasena()) || u.getContrasena().length() < 6) {
			throw new BadRequestException("La contraseña es obligatoria y debe tener mínimo 6 caracteres");
		}
		if (isBlank(u.getRol())) {
			throw new BadRequestException("El rol es obligatorio");
		}
		if (isBlank(u.getEstado())
				|| !(u.getEstado().equalsIgnoreCase(ESTADO_ACTIVO) || u.getEstado().equalsIgnoreCase(ESTADO_INACTIVO))) {
			throw new BadRequestException("El estado es obligatorio y debe ser ACTIVO o INACTIVO");
		}
	}

	private void correoDuplicado(String correo, Long idExcluido) {
		if (repository.existsCorreoInOtherUsuario(correo.trim(), idExcluido)) {
			throw new BadRequestException("Ya existe un usuario con ese correo");
		}
	}

	private void validarId(Long id) {
		if (id == null || id <= 0) {
			throw new BadRequestException("El ID no es valido");
		}
	}

	private static String normalizarEstado(String estado) {
		return estado == null ? null : estado.trim().toUpperCase(Locale.ROOT);
	}

	private static boolean equalsIgnoreCase(String a, String b) {
		return a != null && a.equalsIgnoreCase(b);
	}

	private static String trim(String valor) {
		return valor == null ? null : valor.trim();
	}

	private static boolean isBlank(String texto) {
		return texto == null || texto.isBlank();
	}
}
