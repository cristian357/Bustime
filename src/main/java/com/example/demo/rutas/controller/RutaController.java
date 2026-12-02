package com.example.demo.rutas.controller;

import com.example.demo.rutas.model.Ruta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/rutas")
public class RutaController {

    private final List<Ruta> rutas = new ArrayList<>();
    private Long contadorId = 1L;

    // GET: Listar rutas y filtrar por empresa
    @GetMapping
    public ResponseEntity<List<Ruta>> listar(
            @RequestParam(required = false) String empresa) {

        if (empresa == null) {
            return ResponseEntity.ok(rutas);
        }

        List<Ruta> resultado = new ArrayList<>();

        for (Ruta ruta : rutas) {
            if (ruta.getEmpresa().equalsIgnoreCase(empresa)) {
                resultado.add(ruta);
            }
        }

        return ResponseEntity.ok(resultado);
    }

    // GET: Consultar ruta por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> consultar(@PathVariable Long id) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Ruta ruta = buscarPorId(id);

        if (ruta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Ruta no encontrada");
        }

        return ResponseEntity.ok(ruta);
    }

    // POST: Registrar una ruta
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Ruta ruta) {

        if (!datosValidos(ruta)) {
            return ResponseEntity.badRequest()
                    .body("Datos incompletos o incorrectos");
        }

        ruta.setId(contadorId++);
        rutas.add(ruta);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ruta);
    }

    // PUT: Actualizar completamente una ruta
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody Ruta datos) {

        if (id <= 0 || !datosValidos(datos)) {
            return ResponseEntity.badRequest()
                    .body("Datos incorrectos");
        }

        Ruta ruta = buscarPorId(id);

        if (ruta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Ruta no encontrada");
        }

        ruta.setNumeroRuta(datos.getNumeroRuta());
        ruta.setEmpresa(datos.getEmpresa());
        ruta.setOrigen(datos.getOrigen());
        ruta.setDestino(datos.getDestino());
        ruta.setEstado(datos.getEstado());

        return ResponseEntity.ok(ruta);
    }

    // PATCH: Actualizar parcialmente una ruta
    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Ruta datos) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Ruta ruta = buscarPorId(id);

        if (ruta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Ruta no encontrada");
        }

        Ruta actualizada = new Ruta(
                id,
                datos.getNumeroRuta() != null
                        ? datos.getNumeroRuta() : ruta.getNumeroRuta(),
                datos.getEmpresa() != null
                        ? datos.getEmpresa() : ruta.getEmpresa(),
                datos.getOrigen() != null
                        ? datos.getOrigen() : ruta.getOrigen(),
                datos.getDestino() != null
                        ? datos.getDestino() : ruta.getDestino(),
                datos.getEstado() != null
                        ? datos.getEstado() : ruta.getEstado()
        );

        if (!datosValidos(actualizada)) {
            return ResponseEntity.badRequest()
                    .body("Datos incorrectos");
        }

        int posicion = rutas.indexOf(ruta);
        rutas.set(posicion, actualizada);

        return ResponseEntity.ok(actualizada);
    }

    // DELETE: Eliminar una ruta
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Ruta ruta = buscarPorId(id);

        if (ruta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Ruta no encontrada");
        }

        rutas.remove(ruta);

        return ResponseEntity.noContent().build();
    }

    // Buscar una ruta por ID
    private Ruta buscarPorId(Long id) {

        for (Ruta ruta : rutas) {
            if (ruta.getId().equals(id)) {
                return ruta;
            }
        }

        return null;
    }

    // Validar los datos de la ruta
    private boolean datosValidos(Ruta ruta) {

        return ruta != null
                && ruta.getNumeroRuta() != null
                && !ruta.getNumeroRuta().isBlank()
                && ruta.getEmpresa() != null
                && !ruta.getEmpresa().isBlank()
                && ruta.getOrigen() != null
                && !ruta.getOrigen().isBlank()
                && ruta.getDestino() != null
                && !ruta.getDestino().isBlank()
                && ruta.getEstado() != null
                && (ruta.getEstado().equalsIgnoreCase("Activa")
                || ruta.getEstado().equalsIgnoreCase("Inactiva"))
                && rutaPermitida(ruta);
    }

    // Validar las rutas incluidas en BusTime
    private boolean rutaPermitida(Ruta ruta) {

        return switch (ruta.getEmpresa().toUpperCase()) {
            case "BASA" -> List.of("1", "6", "33", "36")
                    .contains(ruta.getNumeroRuta());

            case "COOBURQUIN" -> List.of("8", "10", "14", "16", "38")
                    .contains(ruta.getNumeroRuta());

            case "TUCM" -> List.of("19", "20", "22")
                    .contains(ruta.getNumeroRuta());

            default -> false;
        };
    }
}
