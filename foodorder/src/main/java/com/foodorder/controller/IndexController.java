package com.foodorder.controller;

import com.foodorder.service.CategoriaService;
import com.foodorder.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author Estebankito
 */

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    @GetMapping("/")
    public String inicio(@RequestParam(required = false) Integer idCategoria, Model model) {
        // HU05: si viene una categoria se filtra con la consulta JPQL
        if (idCategoria == null) {
            model.addAttribute("productos", productoService.getProductos(true));
        } else {
            model.addAttribute("productos", productoService.getProductosPorCategoria(idCategoria));
            model.addAttribute("idCategoria", idCategoria);
        }
        model.addAttribute("categorias", categoriaService.getCategorias());
        return "index";
    }

}
