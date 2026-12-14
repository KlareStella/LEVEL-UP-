package tienda_backend.controller;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tienda_backend.dto.registroUsuarioDTO;
import tienda_backend.dto.usuarioRespuestaDTO;
import tienda_backend.entidades.usuario;
import tienda_backend.service.usuarioService;
import tienda_backend.dto.actualizarUsuarioDTO;

@Tag(name = "Usuarios", description = "Administración de usuarios (solo ADMIN), salvo el registro")
@RestController
@RequestMapping("/api/v1/usuarios")
public class usuarioController {

    private final usuarioService service;

    public usuarioController(usuarioService service) {
        this.service = service;
    }

    private usuarioRespuestaDTO convertir(usuario u) {
        return usuarioRespuestaDTO.de(u);
    }

    @Operation(
        summary = "Registrar un usuario",
        description = "Crea un usuario con rol CLIENTE (el rol no se puede elegir). Requiere RUN válido (sin puntos ni guion, "
            + "con dígito verificador), región, comuna y dirección. La contraseña se guarda cifrada.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos, RUN incorrecto, o RUN/correo ya registrados")
    })
    @PostMapping("/registro")
    public ResponseEntity<usuarioRespuestaDTO> registrar(
            @Valid @RequestBody registroUsuarioDTO datos) {

        usuario creado = service.registrar(datos);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convertir(creado));
    }

    @Operation(
        summary = "Listar usuarios",
        description = "Devuelve todos los usuarios (sin contraseña). Solo el rol ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de usuarios"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    })
    @GetMapping
    public java.util.List<usuarioRespuestaDTO> listar() {
        return service.listar()
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Operation(
        summary = "Buscar usuario por id o RUN",
        description = "La referencia puede ser el id numérico o el RUN sin puntos ni guion. Solo el rol ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
        @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id o RUN")
    })
    @GetMapping("/{referencia}")
    public usuarioRespuestaDTO buscar(
            @Parameter(description = "Id numérico o RUN del usuario", example = "10000013K")
            @PathVariable String referencia) {
        return convertir(service.buscarPorReferencia(referencia));
    }

    @Operation(
        summary = "Actualizar usuario",
        description = "Cambia nombre, correo y (opcionalmente) región, comuna y dirección. No modifica RUN, rol ni contraseña. Solo el rol ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o correo ya registrado"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
        @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id o RUN")
    })
    @PutMapping("/{referencia}")
    public usuarioRespuestaDTO actualizar(
            @Parameter(description = "Id numérico o RUN del usuario", example = "10000013K")
            @PathVariable String referencia,
            @Valid @RequestBody actualizarUsuarioDTO datos) {

        usuario cambios = new usuario();
        cambios.setNombre(datos.nombre());
        cambios.setCorreo(datos.correo());
        cambios.setRegion(datos.region());
        cambios.setComuna(datos.comuna());
        cambios.setDireccion(datos.direccion());

        Long id = service.buscarPorReferencia(referencia).getId();

        return convertir(service.actualizar(id, cambios));
    }

    @Operation(
        summary = "Eliminar usuario",
        description = "Elimina un usuario. Solo el rol ADMIN. Falla con 409 si tiene boletas asociadas.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
        @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id o RUN"),
        @ApiResponse(responseCode = "409", description = "El usuario tiene boletas asociadas")
    })
    @DeleteMapping("/{referencia}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Id numérico o RUN del usuario", example = "10000013K")
            @PathVariable String referencia) {

        service.eliminar(service.buscarPorReferencia(referencia).getId());

        return ResponseEntity.noContent().build();
    }

}
