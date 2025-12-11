package com.levelup.backend.controller;

import com.levelup.backend.model.*;
import com.levelup.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/boletas")
public class BoletaController {

    @Autowired private BoletaRepository boletaRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ProductoRepository productoRepository;

    @GetMapping
    public List<Boleta> getAll() { return boletaRepository.findAll(); }

    @GetMapping("/usuario/{id}")
    public List<Boleta> getByUsuario(@PathVariable Long id) { return boletaRepository.findByUsuarioId(id); }

    @PostMapping
    @Transactional
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> crearCompra(@RequestBody Map<String, Object> payload) {
        try {
            Long usuarioId = Long.valueOf(payload.get("usuarioId").toString());
            List<Map<String, Object>> items = (List<Map<String, Object>>) payload.get("items");
            String cupon = (String) payload.get("cupon");

            Usuario usuario = usuarioRepository.findById(usuarioId)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            Boleta boleta = new Boleta();
            boleta.setUsuario(usuario);
            boleta.setEstado("PAGADO");

            List<DetalleBoleta> detalles = new ArrayList<>();
            int totalCompra = 0;

            for (Map<String, Object> item : items) {
                Long prodId = Long.valueOf(item.get("id").toString());
                int cantidad = (int) item.get("quantity");

                Producto p = productoRepository.findById(prodId)
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

                if (p.getStock() < cantidad) {
                    throw new RuntimeException("Sin stock suficiente para: " + p.getNombre());
                }

                p.setStock(p.getStock() - cantidad);
                productoRepository.save(p);

                DetalleBoleta detalle = new DetalleBoleta();
                detalle.setBoleta(boleta);
                detalle.setProducto(p);
                detalle.setCantidad(cantidad);
                detalle.setPrecioUnitario(p.getPrecio());
                detalles.add(detalle);
                
                totalCompra += p.getPrecio() * cantidad;
            }

            if ("LEVELUP10".equals(cupon)) {
                totalCompra = (int) (totalCompra * 0.90);
            }

            boleta.setTotal(totalCompra);
            boleta.setDetalles(detalles);

            return ResponseEntity.ok(boletaRepository.save(boleta));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}