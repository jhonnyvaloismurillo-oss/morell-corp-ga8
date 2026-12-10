package co.morell.proveedor.auth.config;

import co.morell.proveedor.auth.entity.Rol;
import co.morell.proveedor.auth.entity.Usuario;
import co.morell.proveedor.auth.repository.RolRepository;
import co.morell.proveedor.auth.repository.UsuarioRepository;
import co.morell.proveedor.cliente.entity.Persona;
import co.morell.proveedor.cliente.repository.PersonaRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Component
@Profile("demo")
public class DatosIniciales implements CommandLineRunner {

    private final RolRepository roles;
    private final UsuarioRepository usuarios;
    private final PersonaRepository personas;
    private final PasswordEncoder encoder;

    public DatosIniciales(
            RolRepository roles,
            UsuarioRepository usuarios,
            PersonaRepository personas,
            PasswordEncoder encoder) {

        this.roles = roles;
        this.usuarios = usuarios;
        this.personas = personas;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        crearUsuario(
            "admin_demo", "ADMINISTRADOR",
            "999000010", "Administrador",
            "DEMO_ADMIN_PASSWORD");

        crearUsuario(
            "empleado_demo", "EMPLEADO",
            "999000011", "Empleado",
            "DEMO_EMPLEADO_PASSWORD");

        crearUsuario(
            "cliente_demo", "CLIENTE",
            "999000012", "Cliente",
            "DEMO_CLIENTE_PASSWORD");

        System.out.println(
            "Inicializacion de usuarios de prueba completada.");
    }

    private void crearUsuario(
            String nombreUsuario,
            String nombreRol,
            String documento,
            String nombres,
            String variable) {

        if (usuarios.existsByNombreUsuario(nombreUsuario)) {
            return;
        }

        String clave = System.getenv(variable);

        if (clave == null || clave.isBlank()
                || clave.length() < 12
                || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                "Configurar una clave valida para " + variable);
        }

        Rol rol = roles.findByNombre(nombreRol)
            .orElseGet(() -> {
                Rol nuevo = new Rol();
                nuevo.setNombre(nombreRol);
                nuevo.setDescripcion("Perfil de prueba academica");
                nuevo.setEstado(true);
                return roles.saveAndFlush(nuevo);
            });

        Persona persona = personas.findByNumeroDocumento(documento)
            .orElseGet(() -> {
                Persona nueva = new Persona();
                nueva.setTipoDocumento("CC");
                nueva.setNumeroDocumento(documento);
                nueva.setNombres(nombres);
                nueva.setApellidos("Demostracion");
                return personas.saveAndFlush(nueva);
            });

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setPersona(persona);
        usuario.setRol(rol);
        usuario.setClaveHash(encoder.encode(clave));
        usuario.setEstado(true);

        usuarios.saveAndFlush(usuario);
    }
}
