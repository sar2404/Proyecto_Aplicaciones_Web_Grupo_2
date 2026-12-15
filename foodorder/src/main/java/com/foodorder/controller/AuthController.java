package com.foodorder.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// El POST de /login y el /logout los procesa Spring Security (ver SecurityConfig)
@Controller
public class AuthController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Acepta GET y POST, porque el error puede venir de un formulario
    @RequestMapping("/acceso_denegado")
    public String accesoDenegado() {
        return "acceso_denegado";
    }

}
