package co.morell.proveedor.service;

import co.morell.proveedor.entity.Proveedor;
import co.morell.proveedor.repository.ProveedorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProveedorServiceTest {

    private ProveedorRepository repository;
    private ProveedorService service;
    private Proveedor proveedor;

    @BeforeEach
    void preparar() {
        repository = mock(ProveedorRepository.class);
        service = new ProveedorService(repository);

        proveedor = new Proveedor();
        proveedor.setNit("GA8-TEST-001");
        proveedor.setRazonSocial("Proveedor de prueba");
        proveedor.setEstado(true);
    }

    @Test
    void crearProveedor() {
        when(repository.existsByNit(proveedor.getNit()))
                .thenReturn(false);
        when(repository.saveAndFlush(proveedor))
                .thenReturn(proveedor);

        assertSame(proveedor, service.crear(proveedor));
        verify(repository).saveAndFlush(proveedor);
    }

    @Test
    void rechazarNitDuplicado() {
        when(repository.existsByNit(proveedor.getNit()))
                .thenReturn(true);

        var error = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(proveedor));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void listarProveedores() {
        when(repository.findAll())
                .thenReturn(List.of(proveedor));

        assertEquals(List.of(proveedor), service.listar());
    }

    @Test
    void consultarProveedorExistente() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(proveedor));

        assertSame(proveedor, service.consultar(1L));
    }

    @Test
    void consultarProveedorInexistente() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                ResponseStatusException.class,
                () -> service.consultar(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void actualizarProveedor() {
        Proveedor datos = new Proveedor();
        datos.setNit("GA8-TEST-001");
        datos.setRazonSocial("Proveedor actualizado");
        datos.setEstado(false);

        when(repository.findById(1L))
                .thenReturn(Optional.of(proveedor));
        when(repository.saveAndFlush(proveedor))
                .thenReturn(proveedor);

        Proveedor resultado = service.actualizar(1L, datos);

        assertEquals("Proveedor actualizado",
                resultado.getRazonSocial());
        assertFalse(resultado.getEstado());
        verify(repository).saveAndFlush(proveedor);
    }

    @Test
    void rechazarActualizacionConNitDuplicado() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(proveedor));

        when(repository.existsByNitAndIdProveedorNot(
                proveedor.getNit(), 1L)).thenReturn(true);

        var error = assertThrows(
                ResponseStatusException.class,
                () -> service.actualizar(1L, proveedor));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void eliminarProveedorExistente() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(proveedor));

        service.eliminar(1L);

        verify(repository).delete(proveedor);
        verify(repository).flush();
    }

    @Test
    void eliminarProveedorInexistente() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                ResponseStatusException.class,
                () -> service.eliminar(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(repository, never()).delete(any());
    }
}
