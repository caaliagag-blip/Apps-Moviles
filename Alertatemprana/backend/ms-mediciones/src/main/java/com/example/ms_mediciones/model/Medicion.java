package com.example.ms_mediciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "mediciones")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Medicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer galponId;

    @NotBlank
    @Column(nullable = false)
    private String nombreGalpon;

    @NotNull
    @DecimalMin("-10.0")
    @DecimalMax("60.0")
    @Column(nullable = false)
    private Double temperatura;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    @Column(nullable = false)
    private Double humedad;

    @NotBlank
    @Column(nullable = false)
    private String estado;

    @NotBlank
    @Column(nullable = false)
    private String fechaHora;
}