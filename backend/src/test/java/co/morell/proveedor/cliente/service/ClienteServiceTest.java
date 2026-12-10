package co.morell.proveedor.cliente.service;

import co.morell.proveedor.cliente.entity.Cliente;
import co.morell.proveedor.cliente.repository.ClienteRepository;
import co.morell.proveedor.cliente.repository.PersonaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClienteServiceTest {

    private ClienteRepository clientes;
    private PersonaRepository personas;
    private ClienteService servicio;

    @BeforeEach
    void preparar() {
        clientes = mock(ClienteRepository.class);
        personas = mock(PersonaRepository.class);
        servicio = new ClienteService(clientes, personas);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private void autenticar(String rol) {
        var autenticacion =
            new UsernamePasswordAuthenticationToken(
                "usuario_prueba",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + rol))
            );

        SecurityContextHolder.getContext()
            .setAuthentication(autenticacion);
    }

    @Test
    void listarClientes() {
        Cliente cliente = new Cliente();

        when(clientes.findAll()).thenReturn(List.of(cliente));

        assertEquals(1, servicio.listar().size());

        verify(clientes).findAll();
    }

    @Test
    void listarClientesVacios() {
        when(clientes.findAll()).thenReturn(List.of());

        assertTrue(servicio.listar().isEmpty());
    }

    @Test
    void consultarClienteExistente() {
        Cliente cliente = new Cliente();

        when(clientes.findById(1L))
            .thenReturn(Optional.of(cliente));

        assertSame(cliente, servicio.obtener(1L));
    }

    @Test
    void rechazarClienteInexistente() {
        when(clientes.findById(999L))
            .thenReturn(Optional.empty());

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.obtener(999L)
        );

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void administradorPuedeDesactivarCliente() {
        autenticar("ADMINISTRADOR");

        Cliente cliente = new Cliente();
        cliente.setEstado(true);

        when(clientes.findById(1L))
            .thenReturn(Optional.of(cliente));

        servicio.desactivar(1L);

        assertFalse(cliente.getEstado());

        verify(clientes).saveAndFlush(cliente);
    }

    @Test
    void empleadoNoPuedeDesactivarCliente() {
        autenticar("EMPLEADO");

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.desactivar(1L)
        );

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());

        verifyNoInteractions(clientes);
    }

    @Test
    void clienteNoPuedeDesactivarOtroCliente() {
        autenticar("CLIENTE");

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.desactivar(1L)
        );

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());

        verifyNoInteractions(clientes);
    }

    @Test
    void usuarioSinSesionNoPuedeDesactivarCliente() {
        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.desactivar(1L)
        );

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());

        verifyNoInteractions(clientes);
    }

    private co.morell.proveedor.cliente.dto.ClienteRequest datos(
            String documento, boolean estado) {

        return new co.morell.proveedor.cliente.dto.ClienteRequest(
            "CC", documento, "Cliente", "Prueba",
            "3000000000", "prueba@example.com",
            "Direccion de prueba", "Cortinas blackout", estado
        );
    }

    private Cliente clienteExistente() {
        var persona =
            new co.morell.proveedor.cliente.entity.Persona();

        persona.setNumeroDocumento("999000100");
        persona.setTipoDocumento("CC");

        Cliente cliente = new Cliente();
        cliente.setPersona(persona);
        cliente.setEstado(true);

        return cliente;
    }

    @Test
    void crearClienteActivo() {
        autenticar("EMPLEADO");

        when(personas.saveAndFlush(any()))
            .thenAnswer(i -> i.getArgument(0));

        when(clientes.saveAndFlush(any()))
            .thenAnswer(i -> i.getArgument(0));

        var resultado =
            servicio.crear(datos("999000100", true));

        assertTrue(resultado.getEstado());

        assertEquals("999000100",
            resultado.getPersona().getNumeroDocumento());

        verify(personas).saveAndFlush(any());
        verify(clientes).saveAndFlush(any());
    }

    @Test
    void rechazarDocumentoDuplicado() {
        autenticar("ADMINISTRADOR");

        when(personas.existsByNumeroDocumento("999000100"))
            .thenReturn(true);

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.crear(datos("999000100", true))
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());

        verifyNoInteractions(clientes);
    }

    @Test
    void rechazarCorreoDuplicado() {
        autenticar("ADMINISTRADOR");

        when(personas.existsByCorreo("prueba@example.com"))
            .thenReturn(true);

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.crear(datos("999000100", true))
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());

        verifyNoInteractions(clientes);
    }

    @Test
    void empleadoNoPuedeCrearClienteInactivo() {
        autenticar("EMPLEADO");

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.crear(datos("999000100", false))
        );

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());

        verifyNoInteractions(clientes, personas);
    }

    @Test
    void administradorPuedeCrearClienteInactivo() {
        autenticar("ADMINISTRADOR");

        when(personas.saveAndFlush(any()))
            .thenAnswer(i -> i.getArgument(0));

        when(clientes.saveAndFlush(any()))
            .thenAnswer(i -> i.getArgument(0));

        assertFalse(servicio.crear(
            datos("999000100", false)).getEstado());
    }

    @Test
    void empleadoPuedeActualizarCliente() {
        autenticar("EMPLEADO");

        Cliente cliente = clienteExistente();

        when(clientes.findById(1L))
            .thenReturn(Optional.of(cliente));

        when(clientes.saveAndFlush(cliente))
            .thenReturn(cliente);

        var resultado = servicio.actualizar(
            1L, datos("999000100", true));

        assertEquals("Cortinas blackout",
            resultado.getPreferencias());

        assertTrue(resultado.getEstado());

        verify(personas).saveAndFlush(cliente.getPersona());
    }

    @Test
    void empleadoNoPuedeCambiarEstado() {
        autenticar("EMPLEADO");

        when(clientes.findById(1L))
            .thenReturn(Optional.of(clienteExistente()));

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.actualizar(
                1L, datos("999000100", false))
        );

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());

        verifyNoInteractions(personas);
        verify(clientes, never()).saveAndFlush(any());
    }

    @Test
    void rechazarCambioNumeroDocumento() {
        autenticar("ADMINISTRADOR");

        when(clientes.findById(1L))
            .thenReturn(Optional.of(clienteExistente()));

        var error = assertThrows(
            ResponseStatusException.class,
            () -> servicio.actualizar(
                1L, datos("999000200", true))
        );

        assertEquals(HttpStatus.BAD_REQUEST,
            error.getStatusCode());

        verifyNoInteractions(personas);
        verify(clientes, never()).saveAndFlush(any());
    }

}
