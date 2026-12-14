package tienda_backend.dto;

import tienda_backend.entidades.usuario;

public record usuarioRespuestaDTO(
    Long id,
    String nombre,
    String correo,
    String rol,
    String run,
    String region,
    String comuna,
    String direccion
) {

    /** Constructor corto (sin RUN ni dirección). */
    public usuarioRespuestaDTO(Long id, String nombre, String correo, String rol) {
        this(id, nombre, correo, rol, null, null, null, null);
    }

    public static usuarioRespuestaDTO de(usuario u) {
        return new usuarioRespuestaDTO(
            u.getId(),
            u.getNombre(),
            u.getCorreo(),
            u.getRol(),
            u.getRun(),
            u.getRegion(),
            u.getComuna(),
            u.getDireccion()
        );
    }
}
