package tienda_backend.controller;

import tienda_backend.dto.categoriaRespuestaDTO;
import tienda_backend.entidades.categoria;
import tienda_backend.service.categoriaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@Tag(name = "Categorías", description = "Categorías que organizan el catálogo de productos")
@RestController
@RequestMapping("/api/v1/categorias")
public class categoriaController {

    private final categoriaService service;

    public categoriaController(categoriaService service) {
        this.service = service;
    }

    @Operation(
        summary = "Listar categorías",
        description = "Devuelve todas las categorías (id, nombre y descripción). Es una consulta pública: no requiere token.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de categorías (puede venir vacía)")
    })
    @GetMapping
    public List<categoriaRespuestaDTO> listar() {
        return service.listar()
            .stream()
            .map(categoriaRespuestaDTO::de)
            .toList();
    }

    @Operation(
        summary = "Buscar categoría por id",
        description = "Devuelve una categoría. Consulta pública: no requiere token.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoría encontrada"),
        @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
    })
    @GetMapping("/{id}")
    public categoriaRespuestaDTO buscarPorId(@PathVariable Long id) {
        return categoriaRespuestaDTO.de(service.buscarPorId(id));
    }

    @Operation(
        summary = "Crear categoría",
        description = "Crea una categoría nueva. Solo el rol ADMIN. El nombre es obligatorio (máximo 100 caracteres).")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Categoría creada"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos (por ejemplo, nombre vacío)"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    })
    @PostMapping
    public ResponseEntity<categoriaRespuestaDTO> crear(
            @Valid @RequestBody categoria datos) {

        categoria creada = service.guardar(datos);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(categoriaRespuestaDTO.de(creada));
    }

    @Operation(
        summary = "Actualizar categoría",
        description = "Cambia el nombre y la descripción de una categoría. Solo el rol ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoría actualizada"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
        @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
    })
    @PutMapping("/{id}")
    public categoriaRespuestaDTO actualizar(
            @PathVariable Long id,
            @Valid @RequestBody categoria datos) {

        return categoriaRespuestaDTO.de(service.actualizar(id, datos));
    }

    @Operation(
        summary = "Eliminar categoría",
        description = "Elimina una categoría. Solo el rol ADMIN. Falla con 409 si todavía tiene productos asociados.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
        @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id"),
        @ApiResponse(responseCode = "409", description = "La categoría tiene productos asociados")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
