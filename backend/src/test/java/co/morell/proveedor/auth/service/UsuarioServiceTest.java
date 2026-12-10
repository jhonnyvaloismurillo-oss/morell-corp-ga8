package co.morell.proveedor.auth.service;

import co.morell.proveedor.auth.dto.UsuarioRequest;
import co.morell.proveedor.auth.entity.Usuario;
import co.morell.proveedor.auth.entity.Rol;
import co.morell.proveedor.auth.repository.UsuarioRepository;
import co.morell.proveedor.auth.repository.RolRepository;
import co.morell.proveedor.cliente.entity.Persona;
import co.morell.proveedor.cliente.repository.PersonaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {

    private UsuarioRepository usuarios;
    private RolRepository roles;
    private PersonaRepository personas;
    private PasswordEncoder encoder;
    private UsuarioService servicio;

    @BeforeEach
    void preparar() {
        usuarios = mock(UsuarioRepository.class);
        roles = mock(RolRepository.class);
        personas = mock(PersonaRepository.class);
        encoder = mock(PasswordEncoder.class);

        servicio = new UsuarioService(
            usuarios, roles, personas, encoder);
    }

    private UsuarioRequest datos() {
        return new UsuarioRequest(
            "CC",
            "999000100",
            "Usuario",
            "Prueba",
            "usuario_prueba",
            "ClavePrueba2026!",
            "EMPLEADO"
        );
    }

    private Rol rolActivo() {
        Rol rol = new Rol();
        rol.setNombre("EMPLEADO");
        rol.setEstado(true);
        return rol;
    }

    private Usuario usuarioExistente() {

        Persona persona = new Persona();
        persona.setTipoDocumento("CC");
        persona.setNumeroDocumento("999000100");
        persona.setNombres("Usuario");
        persona.setApellidos("Prueba");

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario("usuario_prueba");
        usuario.setPersona(persona);
        usuario.setRol(rolActivo());
        usuario.setEstado(true);

        return usuario;
    }

    @Test
    void listarUsuarios() {

        when(usuarios.findAll())
            .thenReturn(List.of(usuarioExistente()));

        var resultado = servicio.listar();

        assertEquals(1, resultado.size());
        assertEquals("usuario_prueba",
            resultado.get(0).nombreUsuario());
        assertEquals("EMPLEADO",
            resultado.get(0).rol());
    }

    @Test
    void listarSinUsuarios() {

        when(usuarios.findAll())
            .thenReturn(List.of());

        assertTrue(servicio.listar().isEmpty());
    }

    @Test
    void crearUsuarioConClaveProtegida() {

        when(roles.findByNombre("EMPLEADO"))
            .thenReturn(Optional.of(rolActivo()));

        when(personas.findByNumeroDocumento("999000100"))
            .thenReturn(Optional.empty());

        when(personas.saveAndFlush(any(Persona.class)))
            .thenAnswer(i -> i.getArgument(0));

        when(encoder.encode("ClavePrueba2026!"))
            .thenReturn("hash_simulado_para_prueba");

        when(usuarios.saveAndFlush(any(Usuario.class)))
            .thenAnswer(i -> {
                Usuario usuario = i.getArgument(0);

                assertEquals(
                    "hash_simulado_para_prueba",
                    usuario.getClaveHash());

                return usuario;
            });

        var resultado = servicio.crear(datos());

        assertEquals("usuario_prueba",
            resultado.nombreUsuario());

        assertEquals("EMPLEADO", resultado.rol());
        assertTrue(resultado.estado());

        verify(encoder).encode("ClavePrueba2026!");
        verify(personas).saveAndFlush(any(Persona.class));
        verify(usuarios).saveAndFlush(any(Usuario.class));
    }

    @Test
    void rechazarUsuarioDuplicado() {

        when(usuarios.existsByNombreUsuario("usuario_prueba"))
            .thenReturn(true);

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.crear(datos()));

        assertEquals(
            HttpStatus.CONFLICT,
            error.getStatusCode());

        verifyNoInteractions(encoder);
    }

    @Test
    void rechazarRolInexistente() {

        when(roles.findByNombre("EMPLEADO"))
            .thenReturn(Optional.empty());

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.crear(datos()));

        assertEquals(
            HttpStatus.BAD_REQUEST,
            error.getStatusCode());
    }

    @Test
    void rechazarRolInactivo() {

        Rol rol = rolActivo();
        rol.setEstado(false);

        when(roles.findByNombre("EMPLEADO"))
            .thenReturn(Optional.of(rol));

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.crear(datos()));

        assertEquals(
            HttpStatus.BAD_REQUEST,
            error.getStatusCode());
    }

    @Test
    void rechazarPersonaConCuentaExistente() {

        Persona persona = mock(Persona.class);

        when(persona.getIdPersona()).thenReturn(10L);

        when(roles.findByNombre("EMPLEADO"))
            .thenReturn(Optional.of(rolActivo()));

        when(personas.findByNumeroDocumento("999000100"))
            .thenReturn(Optional.of(persona));

        when(usuarios.existsByPersona_IdPersona(10L))
            .thenReturn(true);

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.crear(datos()));

        assertEquals(
            HttpStatus.CONFLICT,
            error.getStatusCode());
    }

    @Test
    void desactivarUsuario() {

        Usuario usuario = usuarioExistente();

        when(usuarios.findById(1L))
            .thenReturn(Optional.of(usuario));

        servicio.desactivar(1L, "admin_demo");

        assertFalse(usuario.getEstado());

        verify(usuarios).saveAndFlush(usuario);
    }

    @Test
    void impedirDesactivacionPropia() {

        when(usuarios.findById(1L))
            .thenReturn(Optional.of(usuarioExistente()));

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.desactivar(
                1L, "usuario_prueba"));

        assertEquals(
            HttpStatus.FORBIDDEN,
            error.getStatusCode());

        verify(usuarios, never())
            .saveAndFlush(any(Usuario.class));
    }

    @Test
    void rechazarUsuarioInexistente() {

        when(usuarios.findById(999L))
            .thenReturn(Optional.empty());

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.desactivar(
                999L, "admin_demo"));

        assertEquals(
            HttpStatus.NOT_FOUND,
            error.getStatusCode());
    }
}
