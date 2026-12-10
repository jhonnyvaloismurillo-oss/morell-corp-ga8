package co.morell.proveedor.cliente.repository;

import co.morell.proveedor.cliente.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByPersona_IdPersona(Long idPersona);
}
