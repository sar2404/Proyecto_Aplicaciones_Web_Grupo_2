package com.foodorder;

import com.foodorder.service.RutaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Las rutas y sus roles se leen de la tabla ruta
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, RutaService rutaService) throws Exception {
        var rutas = rutaService.getRutas();
        http.authorizeHttpRequests(request -> {
            for (var ruta : rutas) {
                if (ruta.isRequiereRol()) {
                    request.requestMatchers(ruta.getRuta()).hasRole(ruta.getRol().getRol());
                } else {
                    request.requestMatchers(ruta.getRuta()).permitAll();
                }
            }
            // Cualquier otra ruta necesita haber iniciado sesion
            request.anyRequest().authenticated();
        });

        // Pantalla propia de login. Los campos del formulario son username y password
        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll());

        // Cerrar sesion: se invalida la sesion y se borra la cookie
        http.logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll());

        // Si no tiene el rol, se muestra una pagina propia
        http.exceptionHandling(exception -> exception.accessDeniedPage("/acceso_denegado"));

        return http.build();
    }

}
