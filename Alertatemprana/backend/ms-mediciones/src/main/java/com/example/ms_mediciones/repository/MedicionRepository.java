package com.example.ms_mediciones.repository;

import com.example.ms_mediciones.model.Medicion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicionRepository
        extends JpaRepository<Medicion, Long> {
}