package co.morell.proveedor.auth.service;

import co.morell.proveedor.auth.dto.UsuarioRequest;
import co.morell.proveedor.auth.dto.UsuarioResponse;
import co.morell.proveedor.auth.entity.Usuario;
import co.morell.proveedor.auth.repository.UsuarioRepository;
import co.morell.proveedor.auth.repository.RolRepository;
import co.morell.proveedor.cliente.entity.Persona;
import co.morell.proveedor.cliente.repository.PersonaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PersonaRepository personas;
    private final PasswordEncoder encoder;

    public UsuarioService(
            UsuarioRepository usuarios,
            RolRepository roles,
            PersonaRepository personas,
            PasswordEncoder encoder) {

        this.usuarios = usuarios;
        this.roles = roles;
        this.personas = personas;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarios.findAll()
            .stream()
            .map(UsuarioResponse::desde)
            .toList();
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest datos) {

        String nombreUsuario = datos.nombreUsuario().strip().toLowerCase(java.util.Locale.ROOT);

        if (nombreUsuario.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nombre de usuario obligatorio");
        }

        if (usuarios.existsByNombreUsuario(nombreUsuario)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El nombre de usuario ya existe");
        }

        if (datos.contrasena()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La clave supera el limite de BCrypt");
        }

        var rol = roles.findByNombre(datos.rol())
            .filter(r -> Boolean.TRUE.equals(r.getEstado()))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Rol invalido o inactivo"));

        Persona persona = personas
            .findByNumeroDocumento(datos.numeroDocumento().trim())
            .orElse(null);

        if (persona != null) {

            if (usuarios.existsByPersona_IdPersona(
                    persona.getIdPersona())) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La persona ya tiene un usuario");
            }

            if (!persona.getNombres().equalsIgnoreCase(
                    datos.nombres().trim())
                || !persona.getApellidos().equalsIgnoreCase(
                    datos.apellidos().trim())
                || !persona.getTipoDocumento().equalsIgnoreCase(
                    datos.tipoDocumento().trim())) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Los datos no coinciden con la persona existente");
            }

        } else {

            persona = new Persona();
            persona.setTipoDocumento(datos.tipoDocumento().trim());
            persona.setNumeroDocumento(datos.numeroDocumento().trim());
            persona.setNombres(datos.nombres().trim());
            persona.setApellidos(datos.apellidos().trim());

            persona = personas.saveAndFlush(persona);
        }

        Usuario usuario = new Usuario();
        usuario.setPersona(persona);
        usuario.setRol(rol);
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setClaveHash(encoder.encode(datos.contrasena()));
        usuario.setEstado(true);

        return UsuarioResponse.desde(
            usuarios.saveAndFlush(usuario));
    }

    @Transactional
    public void desactivar(Long id, String usuarioActual) {

        Usuario usuario = usuarios.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"));

        if (usuario.getNombreUsuario()
                .equalsIgnoreCase(usuarioActual)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No puede desactivar su propia cuenta");
        }

        usuario.setEstado(false);
        usuarios.saveAndFlush(usuario);
    }
}
