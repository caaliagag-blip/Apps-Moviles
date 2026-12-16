package com.example.ms_mediciones.service;

import com.example.ms_mediciones.model.Medicion;
import com.example.ms_mediciones.repository.MedicionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicionService {

    private final MedicionRepository medicionRepository;

    public List<Medicion> listarTodas() {
        return medicionRepository.findAll();
    }

    public Medicion obtenerPorId(Long id) {
        return medicionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicion no encontrada"
                ));
    }

    public Medicion crear(Medicion medicion) {
        medicion.setId(null);
        return medicionRepository.save(medicion);
    }

    public Medicion actualizar(Long id, Medicion datos) {

        Medicion medicion = obtenerPorId(id);

        medicion.setGalponId(datos.getGalponId());
        medicion.setNombreGalpon(datos.getNombreGalpon());
        medicion.setTemperatura(datos.getTemperatura());
        medicion.setHumedad(datos.getHumedad());
        medicion.setEstado(datos.getEstado());
        medicion.setFechaHora(datos.getFechaHora());

        return medicionRepository.save(medicion);
    }

    public void eliminar(Long id) {

        Medicion medicion = obtenerPorId(id);

        medicionRepository.delete(medicion);
    }
}