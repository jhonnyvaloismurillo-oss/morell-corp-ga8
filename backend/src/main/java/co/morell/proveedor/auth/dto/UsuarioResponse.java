package co.morell.proveedor.auth.dto;

import co.morell.proveedor.auth.entity.Usuario;

public record UsuarioResponse(
    Long idUsuario,
    String nombreUsuario,
    String numeroDocumento,
    String nombres,
    String apellidos,
    String rol,
    Boolean estado
) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getIdUsuario(),
            usuario.getNombreUsuario(),
            usuario.getPersona().getNumeroDocumento(),
            usuario.getPersona().getNombres(),
            usuario.getPersona().getApellidos(),
            usuario.getRol().getNombre(),
            usuario.getEstado()
        );
    }
}
