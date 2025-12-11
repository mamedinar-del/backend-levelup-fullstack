package com.levelup.backend;

import com.levelup.backend.model.Producto;
import com.levelup.backend.model.Usuario;
import com.levelup.backend.repository.ProductoRepository;
import com.levelup.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(ProductoRepository productoRepository, 
                                   UsuarioRepository usuarioRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            
            if (productoRepository.count() == 0) {
                System.out.println("--- Base de datos vacía: Creando productos iniciales... ---");

                List<Producto> productosIniciales = List.of(
                    crearProd("Asus ROG Ally X", 899990, "Consolas", "Accede a la máxima potencia del PC Gaming portátil por un precio más inteligente. ", "producto1.jpg", 10),
                    crearProd("Logitech Pro X", 149990, "Periféricos", "Los Logitech G Pro X son audífonos diseñados especialmente para gamers y profesionales de eSports.", "producto2.jpg", 15),
                    crearProd("Silla Gamer GX2000", 49990, "Accesorios", "Presentamos nuestra increíble silla gamer, diseñada para brindarte la máxima comodidad y rendimiento durante tus sesiones de videojuego.", "producto3.jpg", 5),
                    crearProd("AMD Ryzen 5 9600X", 45990, "Componentes", "El AMD Ryzen 5 9600X es un procesador de alto rendimiento orientado a usuarios entusiastas, gamers y creadores de contenido que buscan un equilibrio entre potencia, eficiencia y tecnología de última generación.", "producto4.jpg", 20)
                );

                productoRepository.saveAll(productosIniciales);
                System.out.println("--- ¡Productos creados exitosamente! ---");
            }
        };
    }

    private Producto crearProd(String nombre, Integer precio, String categoria, String descripcion, String img, Integer stock) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setCategoria(categoria);
        p.setDescripcion(descripcion);
        p.setImg("/assets/img/" + img);
        p.setStock(stock);
        return p;
    }
}