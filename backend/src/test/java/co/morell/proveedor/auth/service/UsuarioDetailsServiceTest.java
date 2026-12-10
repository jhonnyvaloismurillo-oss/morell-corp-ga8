package co.morell.proveedor.auth.service;

import co.morell.proveedor.auth.entity.Rol;
import co.morell.proveedor.auth.entity.Usuario;
import co.morell.proveedor.auth.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioDetailsServiceTest {

    private UsuarioRepository repositorio;
    private UsuarioDetailsService servicio;

    private final BCryptPasswordEncoder encoder =
        new BCryptPasswordEncoder();

    @BeforeEach
    void preparar() {
        repositorio = mock(UsuarioRepository.class);
        servicio = new UsuarioDetailsService(repositorio);
    }

    private Usuario usuario(
            String nombreRol,
            boolean usuarioActivo,
            boolean rolActivo) {

        Rol rol = new Rol();
        rol.setNombre(nombreRol);
        rol.setEstado(rolActivo);

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario("usuario_prueba");
        usuario.setClaveHash(
            encoder.encode("ClaveFicticiaDePrueba")
        );
        usuario.setEstado(usuarioActivo);
        usuario.setRol(rol);

        return usuario;
    }

    @Test
    void cargarAdministradorActivo() {
        when(repositorio.findByNombreUsuario("usuario_prueba"))
            .thenReturn(Optional.of(
                usuario("ADMINISTRADOR", true, true)
            ));

        var resultado =
            servicio.loadUserByUsername("usuario_prueba");

        assertTrue(resultado.isEnabled());

        assertTrue(resultado.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority()
                .equals("ROLE_ADMINISTRADOR")));
    }

    @Test
    void cargarEmpleadoActivo() {
        when(repositorio.findByNombreUsuario("usuario_prueba"))
            .thenReturn(Optional.of(
                usuario("EMPLEADO", true, true)
            ));

        var resultado =
            servicio.loadUserByUsername("usuario_prueba");

        assertTrue(resultado.isEnabled());

        assertTrue(resultado.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority()
                .equals("ROLE_EMPLEADO")));
    }

    @Test
    void cargarClienteActivo() {
        when(repositorio.findByNombreUsuario("usuario_prueba"))
            .thenReturn(Optional.of(
                usuario("CLIENTE", true, true)
            ));

        var resultado =
            servicio.loadUserByUsername("usuario_prueba");

        assertTrue(resultado.isEnabled());

        assertTrue(resultado.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority()
                .equals("ROLE_CLIENTE")));
    }

    @Test
    void normalizarNombreUsuario() {
        when(repositorio.findByNombreUsuario("usuario_prueba"))
            .thenReturn(Optional.of(
                usuario("empleado", true, true)
            ));

        var resultado =
            servicio.loadUserByUsername("  USUARIO_PRUEBA  ");

        assertEquals(
            "usuario_prueba",
            resultado.getUsername()
        );

        verify(repositorio)
            .findByNombreUsuario("usuario_prueba");

        assertTrue(resultado.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority()
                .equals("ROLE_EMPLEADO")));
    }

    @Test
    void rechazarUsuarioInexistente() {
        when(repositorio.findByNombreUsuario("inexistente"))
            .thenReturn(Optional.empty());

        assertThrows(
            UsernameNotFoundException.class,
            () -> servicio.loadUserByUsername("inexistente")
        );
    }

    @Test
    void deshabilitarUsuarioInactivo() {
        when(repositorio.findByNombreUsuario("usuario_prueba"))
            .thenReturn(Optional.of(
                usuario("EMPLEADO", false, true)
            ));

        assertFalse(servicio
            .loadUserByUsername("usuario_prueba")
            .isEnabled());
    }

    @Test
    void deshabilitarUsuarioConRolInactivo() {
        when(repositorio.findByNombreUsuario("usuario_prueba"))
            .thenReturn(Optional.of(
                usuario("EMPLEADO", true, false)
            ));

        assertFalse(servicio
            .loadUserByUsername("usuario_prueba")
            .isEnabled());
    }

    @Test
    void verificarCompatibilidadBCrypt() {
        when(repositorio.findByNombreUsuario("usuario_prueba"))
            .thenReturn(Optional.of(
                usuario("ADMINISTRADOR", true, true)
            ));

        var resultado =
            servicio.loadUserByUsername("usuario_prueba");

        assertTrue(encoder.matches(
            "ClaveFicticiaDePrueba",
            resultado.getPassword()
        ));

        assertFalse(encoder.matches(
            "ClaveIncorrecta",
            resultado.getPassword()
        ));
    }
}
