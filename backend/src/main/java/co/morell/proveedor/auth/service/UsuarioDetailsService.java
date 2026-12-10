package co.morell.proveedor.auth.service;

import co.morell.proveedor.auth.entity.Usuario;
import co.morell.proveedor.auth.repository.UsuarioRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    public UsuarioDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String nombreUsuario) {

        String nombre = nombreUsuario.strip()
                .toLowerCase(Locale.ROOT);

        Usuario usuario = usuarios.findByNombreUsuario(nombre)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Credenciales invalidas"));

        boolean habilitado =
                Boolean.TRUE.equals(usuario.getEstado())
                && Boolean.TRUE.equals(usuario.getRol().getEstado());

        return User.withUsername(usuario.getNombreUsuario())
                .password(usuario.getClaveHash())
                .roles(usuario.getRol().getNombre()
                        .toUpperCase(Locale.ROOT))
                .disabled(!habilitado)
                .build();
    }
}
