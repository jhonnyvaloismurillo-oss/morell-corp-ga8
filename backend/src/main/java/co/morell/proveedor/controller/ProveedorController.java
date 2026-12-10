package co.morell.proveedor.controller;

import co.morell.proveedor.entity.Proveedor;
import co.morell.proveedor.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import java.util.List;
/** API REST local: valida entradas y devuelve estados HTTP. */
@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {
    private final ProveedorService service;
    /**
     * Inyecta el servicio del módulo.
     * @param service servicio de proveedores
     */
    public ProveedorController(ProveedorService service) {
        this.service = service;
    }
    /**
     * Registra un proveedor validado.
     * @param proveedor datos recibidos
     * @return proveedor persistido
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Proveedor crear(@Valid @RequestBody Proveedor proveedor) {
        return service.crear(proveedor);
    }
    /**
     * Lista los proveedores existentes.
     * @return lista de proveedores
     */
    @GetMapping
    public List<Proveedor> listar() {
        return service.listar();
    }
    /**
     * Consulta un proveedor por identificador.
     * @param id identificador del proveedor
     * @return proveedor encontrado
     */
    @GetMapping("/{id}")
    public Proveedor consultar(@PathVariable Long id) {
        return service.consultar(id);
    }
    /**
     * Actualiza los datos del proveedor existente.
     * @param id identificador del proveedor
     * @param proveedor datos nuevos
     * @return proveedor actualizado
     */
    @PutMapping("/{id}")
    public Proveedor actualizar(@PathVariable Long id,
            @Valid @RequestBody Proveedor proveedor) {
        return service.actualizar(id, proveedor);
    }
    /**
     * Elimina el proveedor solicitado.
     * @param id identificador del proveedor
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
