package co.morell.proveedor.auth.dto;

import jakarta.validation.constraints.*;

public record UsuarioRequest(

    @NotBlank
    @Size(max = 20)
    String tipoDocumento,

    @NotBlank
    @Size(max = 20)
    String numeroDocumento,

    @NotBlank
    @Size(max = 80)
    String nombres,

    @NotBlank
    @Size(max = 80)
    String apellidos,

    @NotBlank
    @Size(max = 60)
    String nombreUsuario,

    @NotBlank
    @Size(min = 12, max = 72)
    String contrasena,

    @NotBlank
    @Pattern(regexp = "ADMINISTRADOR|EMPLEADO|CLIENTE")
    String rol

) {}
