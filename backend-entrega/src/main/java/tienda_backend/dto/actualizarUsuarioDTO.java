package tienda_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record actualizarUsuarioDTO(
    @NotBlank String nombre,
    @NotBlank @Email String correo,
    @Size(max = 100) String region,
    @Size(max = 100) String comuna,
    @Size(max = 300) String direccion
) {

    public actualizarUsuarioDTO(String nombre, String correo) {
        this(nombre, correo, null, null, null);
    }
}
