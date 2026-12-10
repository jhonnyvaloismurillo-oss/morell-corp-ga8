package co.morell.proveedor.cliente.service;

import co.morell.proveedor.cliente.entity.Cliente;
import co.morell.proveedor.cliente.entity.Persona;
import co.morell.proveedor.cliente.dto.ClienteRequest;
import co.morell.proveedor.cliente.repository.ClienteRepository;
import co.morell.proveedor.cliente.repository.PersonaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clientes;
    private final PersonaRepository personas;

    public ClienteService(
            ClienteRepository clientes,
            PersonaRepository personas) {
        this.clientes = clientes;
        this.personas = personas;
    }

    @Transactional(readOnly = true)
    public List<Cliente> listar() {
        return clientes.findAll();
    }

    @Transactional(readOnly = true)
    public Cliente obtener(Long id) {
        return clientes.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Cliente no encontrado"));
    }

    public Cliente crear(ClienteRequest datos) {

        if (!esAdministrador() && !Boolean.TRUE.equals(datos.estado())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tiene permiso para registrar clientes inactivos");
        }


        String documento = datos.numeroDocumento().strip();

        if (personas.existsByNumeroDocumento(documento)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El documento ya se encuentra registrado");
        }

        String correo = opcional(datos.correo());

        if (correo != null && personas.existsByCorreo(correo)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo ya se encuentra registrado");
        }

        Persona persona = new Persona();
        aplicarDatos(persona, datos);
        persona = personas.saveAndFlush(persona);

        Cliente cliente = new Cliente();
        cliente.setPersona(persona);
        cliente.setPreferencias(opcional(datos.preferencias()));
        cliente.setEstado(datos.estado());

        return clientes.saveAndFlush(cliente);
    }

    public Cliente actualizar(Long id, ClienteRequest datos) {

        Cliente cliente = obtener(id);

        if (!esAdministrador()
                && !java.util.Objects.equals(
                    cliente.getEstado(), datos.estado())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tiene permiso para cambiar el estado del cliente");
        }

        Persona persona = cliente.getPersona();

        String documento = datos.numeroDocumento().strip();

        if (!persona.getNumeroDocumento().equals(documento)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se permite cambiar el documento de identidad");
        }

        aplicarDatos(persona, datos);
        personas.saveAndFlush(persona);

        cliente.setPreferencias(opcional(datos.preferencias()));
        cliente.setEstado(datos.estado());

        return clientes.saveAndFlush(cliente);
    }

    public void desactivar(Long id) {
        if (!esAdministrador()) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tiene permiso para desactivar clientes");
        }

        Cliente cliente = obtener(id);
        cliente.setEstado(false);
        clientes.saveAndFlush(cliente);
    }

    private void aplicarDatos(Persona persona, ClienteRequest datos) {
        persona.setTipoDocumento(datos.tipoDocumento().strip());
        persona.setNumeroDocumento(datos.numeroDocumento().strip());
        persona.setNombres(datos.nombres().strip());
        persona.setApellidos(datos.apellidos().strip());
        persona.setTelefono(opcional(datos.telefono()));
        persona.setCorreo(opcional(datos.correo()));
        persona.setDireccion(opcional(datos.direccion()));
    }

    private boolean esAdministrador() {
        var auth = org.springframework.security.core.context
            .SecurityContextHolder.getContext().getAuthentication();

        return auth != null && auth.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMINISTRADOR".equals(
                a.getAuthority()));
    }

    private String opcional(String valor) {
        return valor == null || valor.isBlank()
            ? null : valor.strip();
    }
}
