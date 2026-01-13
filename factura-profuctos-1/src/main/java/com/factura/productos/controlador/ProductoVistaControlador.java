package com.factura.productos.controlador;

import com.factura.productos.modelo.Producto;
import com.factura.productos.repositorio.ProductoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/productos")
public class ProductoVistaControlador {

    @Autowired
    private ProductoRepositorio productoRepositorio;

    @GetMapping
    public String listar(Model model) {
        List<Producto> productos = productoRepositorio.findAll();
        double total = productos.stream().mapToDouble(Producto::calcularTotal).sum();
        model.addAttribute("productos", productos);
        model.addAttribute("total", total);
        return "productos";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("producto", new Producto());
        return "nuevo";
    }

    @PostMapping
    public String guardar(@ModelAttribute Producto producto) {
        productoRepositorio.save(producto);
        return "redirect:/productos";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Producto producto = productoRepositorio.findById(id).orElseThrow();
        model.addAttribute("producto", producto);
        return "editar";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id, @ModelAttribute Producto producto) {
        Producto existente = productoRepositorio.findById(id).orElseThrow();
        existente.setNombre(producto.getNombre());
        existente.setPrecio(producto.getPrecio());
        existente.setCantidad(producto.getCantidad());
        productoRepositorio.save(existente);
        return "redirect:/productos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        productoRepositorio.deleteById(id);
        return "redirect:/productos";
    }
}
