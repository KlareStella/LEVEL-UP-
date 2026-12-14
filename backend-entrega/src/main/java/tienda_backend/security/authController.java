package tienda_backend.security;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import tienda_backend.dto.registroUsuarioDTO;
import tienda_backend.dto.usuarioRespuestaDTO;

@Tag(name = "Autenticación", description = "Login, registro, renovación del token y datos de la sesión (JWT HS256)")
@RestController
@RequestMapping("/api/v1/auth")
public class authController {

    private final authService service;

    public authController(authService service) {
        this.service = service;
    }

    @Operation(
        summary = "Iniciar sesión",
        description = "Valida correo y contraseña y devuelve un token de acceso (15 min) y un token de renovación (7 días). "
            + "El token de acceso lleva el correo (sub), el id (uid) y el rol (roles).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sesión iniciada: tokens y datos del usuario"),
        @ApiResponse(responseCode = "400", description = "Faltan el correo o la contraseña"),
        @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    })
    @PostMapping("/login")
    public authRespuestaDTO login(@Valid @RequestBody loginDTO datos) {
        return service.login(datos);
    }

    @Operation(
        summary = "Registrar cliente",
        description = "Crea un usuario con rol CLIENTE (RUN con dígito verificador, región, comuna y dirección obligatorios) "
            + "y devuelve la sesión ya iniciada.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Cuenta creada y sesión iniciada"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos, RUN incorrecto, o RUN/correo ya registrados")
    })
    @PostMapping("/register")
    public ResponseEntity<authRespuestaDTO> register(
            @Valid @RequestBody registroUsuarioDTO datos) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(service.registrar(datos));
    }

    @Operation(
        summary = "Renovar la sesión",
        description = "Cambia un token de renovación por un token de acceso nuevo Y un token de renovación nuevo. "
            + "Cada token de renovación sirve una sola vez: si se reutiliza uno ya usado se cierran todas las sesiones del usuario.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tokens nuevos"),
        @ApiResponse(responseCode = "400", description = "Falta el refresh token"),
        @ApiResponse(responseCode = "401", description = "Token inválido, vencido, de otro tipo o ya utilizado")
    })
    @PostMapping("/refresh")
    public authRespuestaDTO refresh(@Valid @RequestBody refreshDTO datos) {
        return service.renovar(datos);
    }

    @Operation(
        summary = "Datos del usuario autenticado",
        description = "Devuelve el usuario dueño del token de acceso, con su rol leído desde la base de datos. "
            + "El frontend lo usa para confirmar el rol con el backend antes de mostrar el panel.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario autenticado"),
        @ApiResponse(responseCode = "401", description = "Falta el token, está vencido o el usuario ya no existe")
    })
    @GetMapping("/me")
    public usuarioRespuestaDTO me(@AuthenticationPrincipal Jwt jwt) {
        return service.perfil(jwt.getSubject());
    }
}
