package com.levelup.backend.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "citas")
public class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreCliente;
    private String telefono;
    private String email;
    private String dispositivo;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaPreferida;

    @Column(length = 1000)
    private String mensaje;
    private String estado;
}