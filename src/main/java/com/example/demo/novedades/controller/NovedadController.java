
package com.example.demo.novedades.controller;

import com.example.demo.novedades.model.Novedad;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/novedades")
public class NovedadController {

    private final List<Novedad> novedades = new ArrayList<>();
    private Long contadorId = 1L;

    // GET: Listar novedades y filtrar por estado
    @GetMapping
    public ResponseEntity<List<Novedad>> listar(
            @RequestParam(required = false) String estado) {

        if (estado == null) {
            return ResponseEntity.ok(novedades);
        }

        List<Novedad> resultado = new ArrayList<>();

        for (Novedad novedad : novedades) {
            if (novedad.getEstado().equalsIgnoreCase(estado)) {
                resultado.add(novedad);
            }
        }

        return ResponseEntity.ok(resultado);
    }

    // GET: Consultar novedad por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> consultar(@PathVariable Long id) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Novedad novedad = buscarPorId(id);

        if (novedad == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Novedad no encontrada");
        }

        return ResponseEntity.ok(novedad);
    }

    // POST: Registrar una novedad
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Novedad novedad) {

        if (!datosValidos(novedad)) {
            return ResponseEntity.badRequest()
                    .body("Datos incompletos o estado incorrecto");
        }

        novedad.setId(contadorId++);
        novedades.add(novedad);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(novedad);
    }

    // PUT: Actualizar completamente una novedad
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody Novedad datos) {

        if (id <= 0 || !datosValidos(datos)) {
            return ResponseEntity.badRequest()
                    .body("Datos incorrectos");
        }

        Novedad novedad = buscarPorId(id);

        if (novedad == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Novedad no encontrada");
        }

        novedad.setTitulo(datos.getTitulo());
        novedad.setDescripcion(datos.getDescripcion());
        novedad.setNumeroRuta(datos.getNumeroRuta());
        novedad.setFecha(datos.getFecha());
        novedad.setEstado(datos.getEstado());

        return ResponseEntity.ok(novedad);
    }

    // PATCH: Actualizar parcialmente una novedad
    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Novedad datos) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Novedad novedad = buscarPorId(id);

        if (novedad == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Novedad no encontrada");
        }

        Novedad actualizada = new Novedad(
                id,
                datos.getTitulo() != null
                        ? datos.getTitulo() : novedad.getTitulo(),
                datos.getDescripcion() != null
                        ? datos.getDescripcion() : novedad.getDescripcion(),
                datos.getNumeroRuta() != null
                        ? datos.getNumeroRuta() : novedad.getNumeroRuta(),
                datos.getFecha() != null
                        ? datos.getFecha() : novedad.getFecha(),
                datos.getEstado() != null
                        ? datos.getEstado() : novedad.getEstado()
        );

        if (!datosValidos(actualizada)) {
            return ResponseEntity.badRequest()
                    .body("Datos incorrectos");
        }

        int posicion = novedades.indexOf(novedad);
        novedades.set(posicion, actualizada);

        return ResponseEntity.ok(actualizada);
    }

    // DELETE: Eliminar una novedad
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Novedad novedad = buscarPorId(id);

        if (novedad == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Novedad no encontrada");
        }

        novedades.remove(novedad);

        return ResponseEntity.noContent().build();
    }

    // Metodo auxiliar para buscar por ID
    private Novedad buscarPorId(Long id) {

        for (Novedad novedad : novedades) {
            if (novedad.getId().equals(id)) {
                return novedad;
            }
        }

        return null;
    }

    // Metodo auxiliar para validar los datos
    private boolean datosValidos(Novedad novedad) {

        return novedad != null
                && novedad.getTitulo() != null
                && !novedad.getTitulo().isBlank()
                && novedad.getDescripcion() != null
                && !novedad.getDescripcion().isBlank()
                && novedad.getNumeroRuta() != null
                && !novedad.getNumeroRuta().isBlank()
                && novedad.getFecha() != null
                && !novedad.getFecha().isBlank()
                && novedad.getEstado() != null
                && (novedad.getEstado().equalsIgnoreCase("Activa")
                || novedad.getEstado().equalsIgnoreCase("Finalizada"));
    }
}
