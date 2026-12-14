package tienda_backend.controller;

import tienda_backend.dto.productoSolicitudDTO;
import tienda_backend.entidades.categoria;
import tienda_backend.entidades.producto;
import tienda_backend.service.productoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Productos", description = "Catálogo de productos (precio, stock, descuento y stock crítico)")
@RestController
@RequestMapping("/api/v1/productos")
public class productoController {

    private final productoService service;

    public productoController(productoService service) {
        this.service = service;
    }

    // DTO de respuesta: no incluye la categoría completa, así no hay referencias circulares en el JSON
    public record productoRespuesta(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String imagen,
        BigDecimal precio,
        int descuento,
        int stock,
        int stockCritico,
        Long categoriaId
    ) {}

    private productoRespuesta convertir(producto p) {
        return new productoRespuesta(
            p.getId(),
            p.getCodigo(),
            p.getNombre(),
            p.getDescripcion(),
            p.getImagen(),
            p.getPrecio(),
            p.getDescuento(),
            p.getStock(),
            p.getStockCritico(),
            p.getCategoria().getId()
        );
    }

    private producto aEntidad(productoSolicitudDTO d) {
        producto p = new producto();

        p.setCodigo(d.codigo());
        p.setNombre(d.nombre());
        p.setDescripcion(d.descripcion());
        p.setImagen(d.imagen());
        p.setPrecio(d.precio());
        p.setDescuento(d.descuento() == null ? 0 : d.descuento());
        p.setStock(d.stock());
        p.setStockCritico(d.stockCritico() == null ? 5 : d.stockCritico());

        categoria c = new categoria();
        c.setId(d.categoriaId());
        p.setCategoria(c);

        return p;
    }

    @Operation(
        summary = "Listar productos",
        description = "Devuelve todos los productos del catálogo. Consulta pública: no requiere token.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de productos (puede venir vacía)")
    })
    @GetMapping
    public List<productoRespuesta> listar() {
        return service.listar()
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Operation(
        summary = "Buscar producto por id o código",
        description = "La referencia puede ser el id numérico (12) o el código del producto (JM001).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
        @ApiResponse(responseCode = "404", description = "No existe un producto con ese id o código")
    })
    @GetMapping("/{referencia}")
    public productoRespuesta buscar(
        @Parameter(description = "Id numérico o código del producto", example = "JM001")
        @PathVariable String referencia
    ) {
        return convertir(service.buscarPorReferencia(referencia));
    }

    @Operation(
        summary = "Buscar productos por nombre",
        description = "Devuelve los productos cuyo nombre contiene el texto indicado (sin distinguir mayúsculas).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Productos que coinciden (puede venir vacía)")
    })
    @GetMapping("/buscar")
    public List<productoRespuesta> buscarPorNombre(
        @Parameter(description = "Texto a buscar en el nombre", example = "mouse")
        @RequestParam String nombre
    ) {
        return service.buscarPorNombre(nombre)
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Operation(
        summary = "Listar productos de una categoría",
        description = "Devuelve los productos que pertenecen a la categoría indicada.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Productos de la categoría (puede venir vacía)")
    })
    @GetMapping("/categoria/{id}")
    public List<productoRespuesta> porCategoria(
        @PathVariable Long id
    ) {
        return service.buscarPorCategoria(id)
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Operation(
        summary = "Crear producto",
        description = "Crea un producto. Solo el rol ADMIN. Si no se envía código se genera uno automáticamente (P0001...). "
            + "El descuento va de 0 a 90 y el stock crítico es el nivel desde el cual se alerta el reabastecimiento.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Producto creado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
        @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese código")
    })
    @PostMapping
    public ResponseEntity<productoRespuesta> crear(
        @Valid @RequestBody productoSolicitudDTO datos
    ) {
        producto creado = service.guardar(aEntidad(datos));

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertir(creado));
    }

    @Operation(
        summary = "Actualizar producto",
        description = "Reemplaza los datos del producto (el código no cambia). Solo el rol ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
        @ApiResponse(responseCode = "404", description = "No existe un producto con ese id o código")
    })
    @PutMapping("/{referencia}")
    public productoRespuesta actualizar(
        @Parameter(description = "Id numérico o código del producto", example = "JM001")
        @PathVariable String referencia,
        @Valid @RequestBody productoSolicitudDTO datos
    ) {
        producto existente = service.buscarPorReferencia(referencia);

        return convertir(service.actualizar(existente.getId(), aEntidad(datos)));
    }

    @Operation(
        summary = "Eliminar producto",
        description = "Elimina un producto. Solo el rol ADMIN. Falla con 409 si el producto ya aparece en alguna boleta.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Producto eliminado"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN"),
        @ApiResponse(responseCode = "404", description = "No existe un producto con ese id o código"),
        @ApiResponse(responseCode = "409", description = "El producto está asociado a boletas")
    })
    @DeleteMapping("/{referencia}")
    public ResponseEntity<Void> eliminar(
        @Parameter(description = "Id numérico o código del producto", example = "JM001")
        @PathVariable String referencia
    ) {
        service.eliminar(service.buscarPorReferencia(referencia).getId());
        return ResponseEntity.noContent().build();
    }
}
