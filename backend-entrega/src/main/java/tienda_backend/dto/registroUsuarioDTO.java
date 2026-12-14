package tienda_backend.dto;

import jakarta.validation.constraints.*;

public record registroUsuarioDTO(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
    String nombre,

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Correo inválido")
    String correo,

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 64, message = "La contraseña debe tener entre 8 y 64 caracteres")
    String contrasena,

    // El dígito verificador se comprueba en usuarioService.registrar (módulo 11)
    @NotBlank(message = "El RUN es obligatorio")
    @Pattern(
        regexp = "^[0-9]{6,8}[0-9Kk]$",
        message = "El RUN debe ir sin puntos ni guion (ej: 10000013K)")
    String run,

    @NotBlank(message = "La región es obligatoria")
    @Size(max = 100)
    String region,

    @NotBlank(message = "La comuna es obligatoria")
    @Size(max = 100)
    String comuna,

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 300, message = "La dirección admite hasta 300 caracteres")
    String direccion

) {

    /** Constructor corto: solo credenciales (sirve para pruebas unitarias). */
    public registroUsuarioDTO(String nombre, String correo, String contrasena) {
        this(nombre, correo, contrasena, null, null, null, null);
    }
}
