package com.example.demo.paraderos.ParaderosController;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.paraderos.model.Paradero;
import com.example.demo.paraderos.service.ParaderoService;

@RestController
@RequestMapping("/api/paraderos")          
@CrossOrigin(origins = "*")
public class Controller {

    private final ParaderoService service;

    public Controller(ParaderoService service) {
        this.service = service;
    }

    
    // GET /api/paraderos
    // GET /api/paraderos?idParadero=5
    @GetMapping
    public ResponseEntity<List<Paradero>> listar(
            @RequestParam(required = false) Long idParadero) {
        
        List<Paradero> lista = service.listar(idParadero);
        return ResponseEntity.ok(lista);
    }

   
    // GET /api/paraderos/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Paradero> buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

  
    // POST /api/paraderos
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Paradero paradero) {
        // Validación completa (campos obligatorios)
        String error = service.validar(paradero, true);
        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        Paradero creado = service.guardar(paradero);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
    // PUT /api/paraderos/{id}  → reemplazo total
    @PutMapping("/{id}")
    public ResponseEntity<?> reemplazar(
            @PathVariable Long id,
            @RequestBody Paradero paradero) {

        // Validación completa
        String error = service.validar(paradero, true);
        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        return service.reemplazar(id, paradero)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

  
    // PATCH /api/paraderos/{id}  → actualización parcial
    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Paradero paradero) {

        // Validación parcial (solo campos enviados)
        String error = service.validar(paradero, false);
        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        return service.actualizarParcial(id, paradero)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    // DELETE /api/paraderos/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boolean eliminado = service.eliminar(id);
        
        if (eliminado) {
            return ResponseEntity.noContent().build();   // 204
        } else {
            return ResponseEntity.notFound().build();    // 404
        }
    }
}