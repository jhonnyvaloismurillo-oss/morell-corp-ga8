package co.morell.proveedor.cliente.dto;

import jakarta.validation.constraints.*;

public record ClienteRequest(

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

    @Size(max = 20)
    String telefono,

    @Email
    @Size(max = 120)
    String correo,

    @Size(max = 180)
    String direccion,

    @Size(max = 300)
    String preferencias,

    @NotNull
    Boolean estado

) {}
