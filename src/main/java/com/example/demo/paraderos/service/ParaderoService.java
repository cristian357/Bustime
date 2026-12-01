package com.example.demo.paraderos.service;

import com.example.demo.paraderos.model.Paradero;
import com.example.demo.paraderos.Repository.ParaderoRepository;
import org.springframework.stereotype.Service;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;


@Service
public class ParaderoService {

	private final ParaderoRepository repository;
	
	public ParaderoService(ParaderoRepository re) {
		repository=re;
	}
	
	public List<Paradero> listar(Long idParadero) {
		if (idParadero==null) {
			return repository.findAll();
		}else {
			return repository.findByIdParadero(idParadero);
		}
	}
	public Optional<Paradero> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Paradero guardar(Paradero p) {
        p.setIdParadero(null);
        return repository.save(p);
    }

    // PUT: reemplaza todos los campos
    public Optional<Paradero> reemplazar(Long id, Paradero n) {
        return repository.findById(id).map(e -> {
            e.setIdRuta(n.getIdRuta());
            e.setOrden(n.getOrden());
            e.setNombreParadero(n.getNombreParadero());
            e.setUbicacion(n.getUbicacion());
            e.setLatitud(n.getLatitud());
            e.setLongitud(n.getLongitud());
            return repository.save(e);
        });
    }

    // PATCH: solo cambia los campos enviados
    public Optional<Paradero> actualizarParcial(Long id, Paradero n) {
        return repository.findById(id).map(e -> {
            if (n.getIdRuta() != null) e.setIdRuta(n.getIdRuta());
            if (n.getOrden() != null) e.setOrden(n.getOrden());
            if (n.getNombreParadero() != null) e.setNombreParadero(n.getNombreParadero());
            if (n.getUbicacion() != null) e.setUbicacion(n.getUbicacion());
            if (n.getLatitud() != null) e.setLatitud(n.getLatitud());
            if (n.getLongitud() != null) e.setLongitud(n.getLongitud());
            return repository.save(e);
        });
    }

    public boolean eliminar(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }

    // Devuelve el mensaje de error o null si es válido.
    // completo=true (POST/PUT) exige los campos obligatorios; false (PATCH) valida solo los enviados.
    public String validar(Paradero p, boolean completo) {
        if (completo) {
            if (p.getIdRuta() == null) return "idRuta es obligatorio";
            if (p.getOrden() == null) return "orden es obligatorio";
            if (p.getNombreParadero() == null || p.getNombreParadero().isBlank())
                return "nombreParadero es obligatorio";
            if (p.getUbicacion() == null || p.getUbicacion().isBlank())
                return "ubicacion es obligatoria";
        }
        if (p.getNombreParadero() != null && p.getNombreParadero().length() > 100)
            return "nombreParadero no puede superar 100 caracteres";
        if (p.getUbicacion() != null && p.getUbicacion().length() > 150)
            return "ubicacion no puede superar 150 caracteres";
        if (p.getLatitud() != null && (p.getLatitud() < -90 || p.getLatitud() > 90))
            return "latitud debe estar entre -90 y 90";
        if (p.getLongitud() != null && (p.getLongitud() < -180 || p.getLongitud() > 180))
            return "longitud debe estar entre -180 y 180";
        return null;
    }
}
