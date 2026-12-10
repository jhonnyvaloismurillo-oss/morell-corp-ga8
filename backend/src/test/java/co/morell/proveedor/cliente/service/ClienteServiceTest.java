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
}
