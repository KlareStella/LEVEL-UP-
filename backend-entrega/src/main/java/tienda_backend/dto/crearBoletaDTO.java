package tienda_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record crearBoletaDTO(
    @NotNull Long usuarioId,
    @NotEmpty List<@NotNull @Valid itemVentaDTO> items,
    @Valid despachoDTO despacho
) {

    /** Compra sin datos de despacho (retiro en tienda / pruebas). */
    public crearBoletaDTO(Long usuarioId, List<itemVentaDTO> items) {
        this(usuarioId, items, null);
    }
}
