package com.levelup.backend.config;

import com.levelup.backend.model.Usuario;
import com.levelup.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (usuarioRepository.findByEmail("admin@levelup.com").isEmpty()) {
            
            Usuario admin = new Usuario();
            admin.setNombre("Administrador Principal");
            admin.setEmail("admin@levelup.com");
            admin.setPassword(passwordEncoder.encode("admin123")); 
            admin.setRole("ADMIN");
            
            usuarioRepository.save(admin);
            System.out.println(" USUARIO ADMIN CREADO EXITOSAMENTE");
            System.out.println(" Email: admin@levelup.com");
            System.out.println(" Pass:  admin123");
        } else {
            System.out.println("El usuario admin ya existe.");
        }
    }
}