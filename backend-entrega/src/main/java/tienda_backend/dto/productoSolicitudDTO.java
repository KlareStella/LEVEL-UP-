package tienda_backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Cuerpo de POST/PUT /productos. */
public record productoSolicitudDTO(

    @Pattern(
        regexp = "^[A-Za-z][A-Za-z0-9-]{2,29}$",
        message = "El código debe empezar con una letra y tener entre 3 y 30 caracteres (letras, números o guion)")
    String codigo,

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
    String nombre,

    @Size(max = 500, message = "La descripción admite hasta 500 caracteres")
    String descripcion,

    @Size(max = 500, message = "La URL de la imagen admite hasta 500 caracteres")
    String imagen,

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor que cero")
    BigDecimal precio,

    @Min(value = 0, message = "El descuento no puede ser negativo")
    @Max(value = 90, message = "El descuento máximo es 90%")
    Integer descuento,

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    Integer stock,

    @Min(value = 0, message = "El stock crítico no puede ser negativo")
    Integer stockCritico,

    @NotNull(message = "La categoría es obligatoria")
    Long categoriaId
) {
}
