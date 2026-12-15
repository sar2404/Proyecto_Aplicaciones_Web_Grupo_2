package com.foodorder.service;

import com.foodorder.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Spring Security usa esta clase para buscar al usuario cuando hace login
@Service("userDetailsService")
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final HttpSession session;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        var usuario = usuarioRepository.findByCorreoAndActivoTrue(correo)
                .orElseThrow(() -> new UsernameNotFoundException("El usuario " + correo + " no existe o esta inactivo."));

        // El nombre se guarda en la sesion para mostrarlo en el encabezado
        session.removeAttribute("usuarioNombre");
        session.setAttribute("usuarioNombre", usuario.getNombre());

        // Cada rol de la tabla usuario_rol se convierte en un rol de seguridad
        List<GrantedAuthority> roles = new ArrayList<>();
        for (var rol : usuario.getRoles()) {
            roles.add(new SimpleGrantedAuthority("ROLE_" + rol.getRol()));
        }
        return new User(usuario.getCorreo(), usuario.getContrasena(), roles);
    }

}
