package com.example.alerta_backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "mediciones")
public class Medicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int galponId;
    private String nombreGalpon;
    private double temperatura;
    private double humedad;
    private String estado;
    private String fechaHora;

    public Medicion() {
    }

    public Medicion(Long id, int galponId, String nombreGalpon, double temperatura, double humedad, String estado, String fechaHora) {
        this.id = id;
        this.galponId = galponId;
        this.nombreGalpon = nombreGalpon;
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.estado = estado;
        this.fechaHora = fechaHora;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getGalponId() {
        return galponId;
    }

    public void setGalponId(int galponId) {
        this.galponId = galponId;
    }

    public String getNombreGalpon() {
        return nombreGalpon;
    }

    public void setNombreGalpon(String nombreGalpon) {
        this.nombreGalpon = nombreGalpon;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public double getHumedad() {
        return humedad;
    }

    public void setHumedad(double humedad) {
        this.humedad = humedad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }
}