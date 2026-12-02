package com.bustime.bus.controller;

import com.bustime.bus.model.Buses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/buses")
public class BusesController {

    private final List<Buses> buses = new ArrayList<>();
    private Long siguienteId = 1L;

    // GET: Listar todos los buses
    @GetMapping
    public ResponseEntity<List<Buses>> listar(
            @RequestParam(required = false) String empresa) {

        if (empresa == null) {
            return ResponseEntity.ok(buses);
        }

        List<Buses> resultado = new ArrayList<>();

        for (Buses vehiculo : buses) {
            if (vehiculo.getEmpresa().equalsIgnoreCase(empresa)) {
                resultado.add(vehiculo);
            }
        }

        return ResponseEntity.ok(resultado);
    }

    // GET: Consultar por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> consultar(@PathVariable Long id) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Buses vehiculo = buscarBuses(id);

        if (vehiculo == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vehiculo no encontrado");
        }

        return ResponseEntity.ok(vehiculo);
    }

    // POST: Registrar
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Buses vehiculo) {

        if (!datosValidos(vehiculo)) {
            return ResponseEntity.badRequest()
                    .body("Los datos son incorrectos");
        }

        if (placaDuplicada(vehiculo.getPlaca(), null)) {
            return ResponseEntity.badRequest()
                    .body("La placa ya esta registrada");
        }

        vehiculo.setId(siguienteId);
        siguienteId++;
        buses.add(vehiculo);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vehiculo);
    }

    // PUT: Actualizar completamente
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody Buses vehiculo) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Buses existente = buscarBuses(id);

        if (existente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vehiculo no encontrado");
        }

        if (!datosValidos(vehiculo)) {
            return ResponseEntity.badRequest()
                    .body("Los datos son incorrectos");
        }

        if (placaDuplicada(vehiculo.getPlaca(), id)) {
            return ResponseEntity.badRequest()
                    .body("La placa ya esta registrada");
        }

        vehiculo.setId(id);
        buses.set(buses.indexOf(existente), vehiculo);

        return ResponseEntity.ok(vehiculo);
    }

    // PATCH: Actualizar parcialmente
    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Buses datos) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Buses existente = buscarBuses(id);

        if (existente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vehiculo no encontrado");
        }

        Buses actualizado = new Buses(
                existente.getId(),
                existente.getPlaca(),
                existente.getNumeroInterno(),
                existente.getEmpresa(),
                existente.getCapacidad(),
                existente.getEstado()
        );

        if (datos.getPlaca() != null) {
            actualizado.setPlaca(datos.getPlaca());
        }

        if (datos.getNumeroInterno() != null) {
            actualizado.setNumeroInterno(datos.getNumeroInterno());
        }

        if (datos.getEmpresa() != null) {
            actualizado.setEmpresa(datos.getEmpresa());
        }

        if (datos.getCapacidad() != null) {
            actualizado.setCapacidad(datos.getCapacidad());
        }

        if (datos.getEstado() != null) {
            actualizado.setEstado(datos.getEstado());
        }

        if (!datosValidos(actualizado)) {
            return ResponseEntity.badRequest()
                    .body("Los datos son incorrectos");
        }

        if (placaDuplicada(actualizado.getPlaca(), id)) {
            return ResponseEntity.badRequest()
                    .body("La placa ya esta registrada");
        }

        buses.set(buses.indexOf(existente), actualizado);

        return ResponseEntity.ok(actualizado);
    }

    // DELETE: Eliminar
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        if (id <= 0) {
            return ResponseEntity.badRequest()
                    .body("El ID no es valido");
        }

        Buses vehiculo = buscarBuses(id);

        if (vehiculo == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vehiculo no encontrado");
        }

        buses.remove(vehiculo);

        return ResponseEntity.noContent().build();
    }

    // Buscar por ID
    private Buses buscarBuses(Long id) {

        for (Buses vehiculo : buses) {
            if (vehiculo.getId().equals(id)) {
                return vehiculo;
            }
        }

        return null;
    }

    // Validar los datos
    private boolean datosValidos(Buses vehiculo) {

        return vehiculo != null
                && vehiculo.getPlaca() != null
                && !vehiculo.getPlaca().isBlank()
                && vehiculo.getNumeroInterno() != null
                && !vehiculo.getNumeroInterno().isBlank()
                && vehiculo.getEmpresa() != null
                && !vehiculo.getEmpresa().isBlank()
                && vehiculo.getCapacidad() != null
                && vehiculo.getCapacidad() > 0
                && vehiculo.getEstado() != null
                && !vehiculo.getEstado().isBlank();
    }

    // Validar placas duplicadas
    private boolean placaDuplicada(String placa, Long id) {

        for (Buses vehiculo : buses) {
            if (vehiculo.getPlaca().trim().equalsIgnoreCase(placa.trim())
                    && !vehiculo.getId().equals(id)) {
                return true;
            }
        }

        return false;
    }
}
