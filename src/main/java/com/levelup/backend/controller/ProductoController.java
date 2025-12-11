package com.levelup.backend.controller;

import com.levelup.backend.model.Producto;
import com.levelup.backend.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired private ProductoRepository productoRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @GetMapping
    public List<Producto> getAll() { return productoRepository.findAll(); }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestParam("nombre") String nombre,
            @RequestParam("precio") Integer precio,
            @RequestParam("categoria") String categoria,
            @RequestParam(value = "stock", required = false) Integer stock,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam(value = "specs", required = false) String specs,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen,
            Authentication authentication) {
        try {
            Producto p = new Producto();
            p.setNombre(nombre);
            p.setPrecio(precio);
            p.setCategoria(categoria);
            p.setStock(stock != null ? stock : 0);
            p.setDescripcion(descripcion);
            p.setSpecs(specs);

            if (authentication != null) {
                p.setLastModifiedBy(authentication.getName());
                p.setLastModifiedDate(LocalDateTime.now());
            }

            if (imagen != null && !imagen.isEmpty()) {
                String fileName = guardarImagenLocal(imagen);
                p.setImg("/api/productos/images/" + fileName);
            } else {
                p.setImg("/assets/img/ps5-caja.png");
            }

            return ResponseEntity.ok(productoRepository.save(p));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al crear: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestParam("nombre") String nombre,
            @RequestParam("precio") Integer precio,
            @RequestParam("categoria") String categoria,
            @RequestParam(value = "stock", required = false) Integer stock,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam(value = "specs", required = false) String specs,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen,
            Authentication authentication) {
        try {
            Producto p = productoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            p.setNombre(nombre);
            p.setPrecio(precio);
            p.setCategoria(categoria);
            if (stock != null) p.setStock(stock);
            if (descripcion != null) p.setDescripcion(descripcion);
            if (specs != null) p.setSpecs(specs);

            if (authentication != null) {
                p.setLastModifiedBy(authentication.getName());
                p.setLastModifiedDate(LocalDateTime.now());
            }

            if (imagen != null && !imagen.isEmpty()) {
                String fileName = guardarImagenLocal(imagen);
                p.setImg("/api/productos/images/" + fileName);
            }

            return ResponseEntity.ok(productoRepository.save(p));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al actualizar: " + e.getMessage());
        }
    }

    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        try {
            Path file = Paths.get(uploadDir).resolve(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        productoRepository.deleteById(id);
        return ResponseEntity.ok("Producto eliminado");
    }

    private String guardarImagenLocal(MultipartFile imagen) throws Exception {
        String fileName = UUID.randomUUID().toString() + "_" + imagen.getOriginalFilename();
        Path rootLocation = Paths.get(uploadDir);
        if (!Files.exists(rootLocation)) Files.createDirectories(rootLocation);
        Files.copy(imagen.getInputStream(), rootLocation.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        return fileName;
    }
}