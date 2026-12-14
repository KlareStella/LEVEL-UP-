package tienda_backend.dto;

import tienda_backend.entidades.categoria;

/**
 * Respuesta de categoría SIN la lista de productos.
 * Evita la referencia circular categoría -> productos -> categoría que
 * generaba un JSON inválido en GET /categorias.
 */
public record categoriaRespuestaDTO(
    Long id,
    String nombre,
    String descripcion
) {

    public static categoriaRespuestaDTO de(categoria c) {
        return new categoriaRespuestaDTO(
            c.getId(),
            c.getNombre(),
            c.getDescripcion()
        );
    }
}
