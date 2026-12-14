package tienda_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos de despacho que viajan con la boleta (se guardan en la tabla boletas). */
public record despachoDTO(

    @NotBlank(message = "La calle y número del despacho son obligatorios")
    @Size(max = 200, message = "La calle admite hasta 200 caracteres")
    String calle,

    @Size(max = 50, message = "El departamento admite hasta 50 caracteres")
    String departamento,

    @NotBlank(message = "La región del despacho es obligatoria")
    @Size(max = 100)
    String region,

    @NotBlank(message = "La comuna del despacho es obligatoria")
    @Size(max = 100)
    String comuna,

    @Size(max = 300, message = "Las indicaciones admiten hasta 300 caracteres")
    String indicaciones
) {
}
