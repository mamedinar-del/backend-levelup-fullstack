package com.levelup.backend.controller;

import com.levelup.backend.model.Cita;
import com.levelup.backend.repository.CitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "http://localhost:5173")
public class CitaController {

    @Autowired
    private CitaRepository citaRepository;

    @PostMapping
    public Cita agendar(@RequestBody Cita cita) {
        System.out.println("--- INTENTO DE AGENDAR CITA ---");
        System.out.println("Cliente: " + cita.getNombreCliente());
        System.out.println("Fecha: " + cita.getFechaPreferida());
        System.out.println("Dispositivo: " + cita.getDispositivo());
        
        if (cita.getNombreCliente() == null) {
            System.out.println("¡ALERTA! El nombre llegó NULO. Revisa el JSON del frontend.");
        }

        cita.setEstado("PENDIENTE");
        Cita guardada = citaRepository.save(cita);
        
        System.out.println("Cita guardada con ID: " + guardada.getId());
        return guardada;
    }
    
    @GetMapping
    public List<Cita> listar() {
        return citaRepository.findAll();
    }
}