package com.foodorder.service;

import com.foodorder.domain.Rol;
import com.foodorder.domain.Usuario;
import com.foodorder.repository.RolRepository;
import com.foodorder.repository.UsuarioRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    // Perfiles que se pueden asignar desde la pantalla de usuarios
    public static final List<String> ROLES = List.of("CLIENTE", "ADMINISTRADOR", "COCINA");

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAll();
    }

    // Devuelve el usuario que inicio sesion, segun Spring Security
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioActual() {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !(autenticacion.getPrincipal() instanceof UserDetails userDetails)) {
            return Optional.empty();
        }
        return usuarioRepository.findByCorreo(userDetails.getUsername());
    }

    // El registro publico siempre crea clientes
    @Transactional
    public void registrar(Usuario usuario) {
        usuario.setIdUsuario(null);
        usuario.setActivo(true);
        save(usuario, ROLES.get(0));
    }

    // Los roles se acumulan: ADMINISTRADOR = ADMINISTRADOR + COCINA + CLIENTE
    private Set<Rol> rolesDelPerfil(String perfil) {
        List<String> nombres = switch (perfil) {
            case "ADMINISTRADOR" -> List.of("ADMINISTRADOR", "COCINA", "CLIENTE");
            case "COCINA" -> List.of("COCINA", "CLIENTE");
            default -> List.of("CLIENTE");
        };
        Set<Rol> roles = new HashSet<>();
        for (String nombre : nombres) {
            roles.add(rolRepository.findByRol(nombre).orElseThrow(() -> new IllegalArgumentException("El rol " + nombre + " no existe.")));
        }
        return roles;
    }

    @Transactional
    public void save(Usuario usuario, String perfil) {
        if (!ROLES.contains(perfil)) {
            throw new IllegalArgumentException("El rol " + perfil + " no es valido.");
        }
        var existente = usuarioRepository.findByCorreo(usuario.getCorreo());
        if (existente.isPresent() && !existente.get().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new IllegalStateException("El correo " + usuario.getCorreo() + " ya esta registrado.");
        }
        String contrasena = usuario.getContrasena();
        if (usuario.getIdUsuario() != null && (contrasena == null || contrasena.isBlank())) {
            // Sin contrasena nueva se conserva la actual
            usuario.setContrasena(usuarioRepository.findById(usuario.getIdUsuario()).orElseThrow(() -> new IllegalArgumentException("El usuario no existe.")).getContrasena());
        } else if (contrasena == null || contrasena.length() < 8) {
            throw new IllegalArgumentException("La contrasena debe tener al menos 8 caracteres.");
        } else {
            usuario.setContrasena(passwordEncoder.encode(contrasena));
        }
        usuario.setRoles(rolesDelPerfil(perfil));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void delete(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new IllegalArgumentException("El usuario con ID " + idUsuario + " no existe.");
        }
        try {
            usuarioRepository.deleteById(idUsuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el usuario. Tiene datos asociados.", e);
        }
    }

}
