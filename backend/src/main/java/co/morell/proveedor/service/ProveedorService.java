package co.morell.proveedor.service;

import co.morell.proveedor.entity.Proveedor;
import co.morell.proveedor.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
/** Coordina las operaciones CRUD dentro de transacciones JPA. */
@Service
@Transactional
public class ProveedorService {
    private final ProveedorRepository repository;
    /**
     * Inyecta el repositorio de persistencia.
     * @param repository repositorio de proveedores
     */
    public ProveedorService(ProveedorRepository repository) {
        this.repository = repository;
    }
    /**
     * Persiste un proveedor nuevo y sincroniza la operación con MySQL.
     * @param proveedor datos del proveedor
     * @return proveedor persistido
     */
    public Proveedor crear(Proveedor proveedor) {
        if (repository.existsByNit(proveedor.getNit())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El NIT ya esta registrado");
        }
        return repository.saveAndFlush(proveedor);
    }
    /**
     * Consulta todos los proveedores.
     * @return proveedores registrados
     */
    @Transactional(readOnly = true)
    public List<Proveedor> listar() {
        return repository.findAll();
    }
    /**
     * Consulta un proveedor por identificador.
     * @param id identificador del proveedor
     * @return proveedor existente
     * @throws ResponseStatusException si no existe
     */
    @Transactional(readOnly = true)
    public Proveedor consultar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado"));
    }
    /**
     * Actualiza el registro sin cambiar su identificador.
     * @param id identificador existente
     * @param datos nuevos datos
     * @return proveedor actualizado
     */
    public Proveedor actualizar(Long id, Proveedor datos) {
        Proveedor proveedor = consultar(id);

        if (repository.existsByNitAndIdProveedorNot(datos.getNit(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El NIT pertenece a otro proveedor");
        }
        proveedor.setNit(datos.getNit());
        proveedor.setRazonSocial(datos.getRazonSocial());
        proveedor.setContacto(datos.getContacto());
        proveedor.setTelefono(datos.getTelefono());
        proveedor.setCorreo(datos.getCorreo());
        proveedor.setDireccion(datos.getDireccion());
        proveedor.setEstado(datos.getEstado());
        return repository.saveAndFlush(proveedor);
    }
    /**
     * Elimina el proveedor existente.
     * @param id identificador del registro
     */
    public void eliminar(Long id) {
        repository.delete(consultar(id));
        repository.flush();
    }
}
