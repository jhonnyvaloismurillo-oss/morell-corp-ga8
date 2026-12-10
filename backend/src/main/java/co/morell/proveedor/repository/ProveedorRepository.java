package co.morell.proveedor.repository;

import co.morell.proveedor.entity.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para la gestion de proveedores.
 * Proyecto Morell Corp S.A.S.
 */
public interface ProveedorRepository
        extends JpaRepository<Proveedor, Long> {

    boolean existsByNit(String nit);

    boolean existsByNitAndIdProveedorNot(
            String nit, Long idProveedor);
}
