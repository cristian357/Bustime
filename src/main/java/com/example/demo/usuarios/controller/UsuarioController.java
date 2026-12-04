package com.proyecto.usuarios.controller;

import com.proyecto.usuarios.model.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    // Lista en memoria: reemplaza a la base de datos
    private final List<Usuario> usuarios = new ArrayList<>();
    private final AtomicLong contador = new AtomicLong(0);

    public UsuarioController() {
        // Datos de ejemplo para poder probar los GET desde el inicio
        usuarios.add(new Usuario(contador.incrementAndGet(), "Ana Gómez", "ana@correo.com", "123456", "ADMINISTRADOR", "ACTIVO"));
        usuarios.add(new Usuario(contador.incrementAndGet(), "Carlos Pérez", "carlos@correo.com", "abcdef", "USUARIO", "ACTIVO"));
    }

    // ===================== GET /api/usuarios =====================
    // Lista todos los usuarios. Filtros opcionales: ?rol=USUARIO&estado=ACTIVO
    @GetMapping
    public ResponseEntity<List<Usuario>> listar(@RequestParam(required = false) String rol,
                                                @RequestParam(required = false) String estado) {
        List<Usuario> resultado = usuarios.stream()
                .filter(u -> rol == null || u.getRol().equalsIgnoreCase(rol))
                .filter(u -> estado == null || u.getEstado().equalsIgnoreCase(estado))
                .toList();
        return ResponseEntity.ok(resultado); // 200
    }

    // ===================== GET /api/usuarios/{id} =====================
    @GetMapping("/{id}")
    public ResponseEntity<?> consultarPorId(@PathVariable Long id) {
        Usuario usuario = buscarUsuario(id);
        if (usuario == null) {
            return noEncontrado(id); // 404
        }
        return ResponseEntity.ok(usuario); // 200
    }

    // ===================== POST /api/usuarios =====================
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Usuario usuario) {
        String problema = validar(usuario, true);
        if (problema != null) {
            return solicitudInvalida(problema); // 400
        }
        if (correoDuplicado(usuario.getCorreo(), null)) {
            return solicitudInvalida("Ya existe un usuario con ese correo"); // 400
        }

        usuario.setId(contador.incrementAndGet());
        usuario.setEstado(usuario.getEstado().toUpperCase());
        usuarios.add(usuario);

        URI ubicacion = URI.create("/api/usuarios/" + usuario.getId());
        return ResponseEntity.created(ubicacion).body(usuario); // 201
    }

    // ===================== PUT /api/usuarios/{id} =====================
    // Actualización COMPLETA: todos los campos son obligatorios
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Usuario datos) {
        Usuario existente = buscarUsuario(id);
        if (existente == null) {
            return noEncontrado(id); // 404
        }
        String problema = validar(datos, true);
        if (problema != null) {
            return solicitudInvalida(problema); // 400
        }
        if (correoDuplicado(datos.getCorreo(), id)) {
            return solicitudInvalida("Ya existe un usuario con ese correo"); // 400
        }

        existente.setNombre(datos.getNombre());
        existente.setCorreo(datos.getCorreo());
        existente.setContrasena(datos.getContrasena());
        existente.setRol(datos.getRol());
        existente.setEstado(datos.getEstado().toUpperCase());
        return ResponseEntity.ok(existente); // 200
    }

    // ===================== PATCH /api/usuarios/{id} =====================
    // Actualización PARCIAL: solo se modifican los campos enviados en el body
    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarParcial(@PathVariable Long id, @RequestBody Usuario datos) {
        Usuario existente = buscarUsuario(id);
        if (existente == null) {
            return noEncontrado(id); // 404
        }
        String problema = validar(datos, false);
        if (problema != null) {
            return solicitudInvalida(problema); // 400
        }
        if (datos.getCorreo() != null && correoDuplicado(datos.getCorreo(), id)) {
            return solicitudInvalida("Ya existe un usuario con ese correo"); // 400
        }

        if (datos.getNombre() != null) existente.setNombre(datos.getNombre());
        if (datos.getCorreo() != null) existente.setCorreo(datos.getCorreo());
        if (datos.getContrasena() != null) existente.setContrasena(datos.getContrasena());
        if (datos.getRol() != null) existente.setRol(datos.getRol());
        if (datos.getEstado() != null) existente.setEstado(datos.getEstado().toUpperCase());
        return ResponseEntity.ok(existente); // 200
    }

    // ===================== DELETE /api/usuarios/{id} =====================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        Usuario usuario = buscarUsuario(id);
        if (usuario == null) {
            return noEncontrado(id); // 404
        }
        usuarios.remove(usuario);
        return ResponseEntity.noContent().build(); // 204
    }

    // ===================== Métodos auxiliares =====================

    // Buscar un usuario por ID
    private Usuario buscarUsuario(Long id) {
        return usuarios.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // Validar los datos. completo = true (POST/PUT): todo obligatorio. false (PATCH): solo lo enviado.
    private String validar(Usuario u, boolean completo) {
        if ((completo || u.getNombre() != null) && esVacio(u.getNombre())) {
            return "El nombre es obligatorio";
        }
        if ((completo || u.getCorreo() != null)
                && (esVacio(u.getCorreo()) || !u.getCorreo().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
            return "El correo es obligatorio y debe tener un formato válido";
        }
        if ((completo || u.getContrasena() != null)
                && (esVacio(u.getContrasena()) || u.getContrasena().length() < 6)) {
            return "La contraseña es obligatoria y debe tener mínimo 6 caracteres";
        }
        if ((completo || u.getRol() != null) && esVacio(u.getRol())) {
            return "El rol es obligatorio";
        }
        if ((completo || u.getEstado() != null)
                && (esVacio(u.getEstado())
                    || !(u.getEstado().equalsIgnoreCase("ACTIVO") || u.getEstado().equalsIgnoreCase("INACTIVO")))) {
            return "El estado es obligatorio y debe ser ACTIVO o INACTIVO";
        }
        return null;
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    // Validar que el correo sea único (idExcluido evita comparar el usuario consigo mismo)
    private boolean correoDuplicado(String correo, Long idExcluido) {
        return usuarios.stream()
                .anyMatch(u -> u.getCorreo().equalsIgnoreCase(correo.trim())
                        && !u.getId().equals(idExcluido));
    }

    private ResponseEntity<Map<String, String>> noEncontrado(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensaje", "Usuario no encontrado con id " + id));
    }

    private ResponseEntity<Map<String, String>> solicitudInvalida(String mensaje) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("mensaje", mensaje));
    }
}
