package com.factura.productos.controlador;

import com.factura.productos.modelo.Producto;
import com.factura.productos.repositorio.ProductoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoControlador {

    @Autowired
    private ProductoRepositorio productoRepositorio;

    @PostMapping
    public ResponseEntity<Producto> crearProducto(@RequestBody Producto producto) {
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        if (producto.getPrecio() < 0 || producto.getCantidad() < 0) {
            return ResponseEntity.badRequest().build();
        }
        Producto guardado = productoRepositorio.save(producto);
        return ResponseEntity.ok(guardado);
    }

    @GetMapping
    public ResponseEntity<List<Producto>> listarProductos() {
        return ResponseEntity.ok(productoRepositorio.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerProducto(@PathVariable Long id) {
        return productoRepositorio.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        return productoRepositorio.findById(id).map(p -> {
            p.setNombre(producto.getNombre());
            p.setPrecio(producto.getPrecio());
            p.setCantidad(producto.getCantidad());
            return ResponseEntity.ok(productoRepositorio.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        if (!productoRepositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        productoRepositorio.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/total")
    public ResponseEntity<Double> calcularTotal() {
        double total = productoRepositorio.findAll()
                .stream()
                .mapToDouble(Producto::calcularTotal)
                .sum();
        return ResponseEntity.ok(total);
    }
}
