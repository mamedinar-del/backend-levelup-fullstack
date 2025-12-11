package com.levelup.backend.model;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    private String password;
    private String nombre;
    private String apellido;
    private String rut;
    private String telefono;
    private String role;
    
    private String region;
    private String comuna;
    private String calle;
    private String numero;
    private String depto;
}