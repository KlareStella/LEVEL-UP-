
package tienda_backend.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import tienda_backend.dto.crearBoletaDTO;
import tienda_backend.entidades.boleta;
import tienda_backend.entidades.detalleBoleta;
import tienda_backend.service.boletaService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import tienda_backend.dto.confirmarBoletaDTO;

@Tag(name = "Boletas", description = "Compras: se crean PENDIENTES y luego se confirman (PAGADA, descuenta stock) o se rechazan (RECHAZADA)")
@RestController
@RequestMapping("/api/v1/boletas")
public class boletaController {

    private final boletaService service;

    public boletaController(boletaService service) {
        this.service = service;
    }

    public record detalleRespuesta(
        Long productoId,
        String nombreProducto,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
    ) {}

    public record despachoRespuesta(
        String calle,
        String departamento,
        String region,
        String comuna,
        String indicaciones
    ) {}

    public record boletaRespuesta(
        Long id,
        Long usuarioId,
        String usuarioRun,
        LocalDateTime fecha,
        BigDecimal total,
        String estado,
        BigDecimal descuentoPorcentaje,
        despachoRespuesta despacho,
        List<detalleRespuesta> detalles
    ) {}

    private boletaRespuesta convertir(boleta b) {

        List<detalleRespuesta> detalles = b.getDetalles()
            .stream()
            .map(this::convertirDetalle)
            .toList();

        // Solo hay despacho si la compra lo registró
        despachoRespuesta despacho = (b.getDespachoCalle() == null)
            ? null
            : new despachoRespuesta(
                b.getDespachoCalle(),
                b.getDespachoDepartamento(),
                b.getDespachoRegion(),
                b.getDespachoComuna(),
                b.getDespachoIndicaciones()
            );

        return new boletaRespuesta(
            b.getId(),
            b.getUsuario().getId(),
            b.getUsuario().getRun(),
            b.getFecha(),
            b.getTotal(),
            b.getEstado(),
            b.getDescuentoPorcentaje(),
            despacho,
            detalles
        );
    }

    private detalleRespuesta convertirDetalle(detalleBoleta d) {
        return new detalleRespuesta(
            d.getProducto().getId(),
            d.getProducto().getNombre(),
            d.getCantidad(),
            d.getPrecioUnitario(),
            d.getSubtotal()
        );
    }

    // ---------- Control de acceso por rol ----------

    private static final String CORREO_DUOC = "@duoc.cl";
    private static final BigDecimal DESCUENTO_DUOC = new BigDecimal("20");

    // Un VENDEDOR solo puede dar hasta este porcentaje; el ADMIN puede llegar a 100
    private static final BigDecimal DESCUENTO_MAX_VENDEDOR = new BigDecimal("20");

    // ADMIN y VENDEDOR pueden operar sobre cualquier boleta
    private boolean esPersonal(Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        return roles != null
            && (roles.contains("ADMIN") || roles.contains("VENDEDOR"));
    }

    private boolean esAdmin(Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        return roles != null && roles.contains("ADMIN");
    }

    // Un CLIENTE solo puede operar sobre sus propias boletas
    private void exigirDueno(Jwt jwt, Long usuarioId) {
        if (esPersonal(jwt)) return;

        Number uid = jwt.getClaim("uid");

        if (uid == null || usuarioId == null
                || uid.longValue() != usuarioId) {
            throw new AccessDeniedException(
                "No puedes acceder a boletas de otro usuario");
        }
    }

    @Operation(
        summary = "Listar todas las boletas",
        description = "Devuelve las boletas de todos los clientes con sus detalles y despacho. Solo ADMIN y VENDEDOR.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de boletas"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El rol no puede ver todas las boletas")
    })
    @GetMapping
    public List<boletaRespuesta> listar() {
        return service.listar()
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Operation(
        summary = "Buscar boleta por id",
        description = "Un CLIENTE solo puede ver sus propias boletas; ADMIN y VENDEDOR pueden ver cualquiera.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta encontrada"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "La boleta pertenece a otro usuario"),
        @ApiResponse(responseCode = "404", description = "No existe una boleta con ese id")
    })
    @GetMapping("/{id}")
    public boletaRespuesta buscar(
        @PathVariable Long id,
        @AuthenticationPrincipal Jwt jwt
    ) {
        boleta b = service.buscarPorId(id);
        exigirDueno(jwt, b.getUsuario().getId());
        return convertir(b);
    }

    @Operation(
        summary = "Listar boletas de un usuario",
        description = "Un CLIENTE solo puede pedir las suyas; ADMIN y VENDEDOR pueden pedir las de cualquier usuario.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boletas del usuario (puede venir vacía)"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "Se pidieron boletas de otro usuario")
    })
    @GetMapping("/usuario/{id}")
    public List<boletaRespuesta> porUsuario(
        @PathVariable Long id,
        @AuthenticationPrincipal Jwt jwt
    ) {
        exigirDueno(jwt, id);
        return service.buscarPorUsuario(id)
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Operation(
        summary = "Listar boletas por estado",
        description = "Estados posibles: PENDIENTE, PAGADA, RECHAZADA. Solo ADMIN y VENDEDOR.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boletas en ese estado (puede venir vacía)"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "El rol no puede listar boletas")
    })
    @GetMapping("/estado/{estado}")
    public List<boletaRespuesta> porEstado(
        @Parameter(description = "PENDIENTE, PAGADA o RECHAZADA", example = "PAGADA")
        @PathVariable String estado
    ) {
        return service.buscarPorEstado(estado)
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Operation(
        summary = "Crear boleta (paso 1 de la compra)",
        description = "Crea la boleta en estado PENDIENTE: valida stock y toma el precio desde el servidor, pero NO descuenta stock. "
            + "Guarda también el despacho si se envía. Un CLIENTE solo puede crear boletas a su nombre.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Boleta creada en estado PENDIENTE"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos, producto repetido o stock insuficiente"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "Se intentó crear una boleta a nombre de otro usuario")
    })
    @PostMapping
    public ResponseEntity<boletaRespuesta> crear(
        @Valid @RequestBody crearBoletaDTO solicitud,
        @AuthenticationPrincipal Jwt jwt
    ) {
        exigirDueno(jwt, solicitud.usuarioId());
        boleta creada = service.crear(solicitud);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertir(creada));
    }

    @Operation(
        summary = "Rechazar boleta (pago rechazado)",
        description = "Pasa una boleta PENDIENTE a RECHAZADA sin tocar el stock.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta rechazada"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "La boleta pertenece a otro usuario"),
        @ApiResponse(responseCode = "404", description = "No existe una boleta con ese id"),
        @ApiResponse(responseCode = "409", description = "La boleta ya no está PENDIENTE")
    })
    @PatchMapping("/{id}/rechazar")
    public boletaRespuesta rechazar(
        @PathVariable Long id,
        @AuthenticationPrincipal Jwt jwt
    ) {
        exigirDueno(jwt, service.buscarPorId(id).getUsuario().getId());
        return convertir(service.rechazar(id));
    }

    @Operation(
        summary = "Confirmar boleta (paso 2 de la compra)",
        description = "Pasa la boleta de PENDIENTE a PAGADA y descuenta el stock. Para un CLIENTE el descuento lo fija el servidor "
            + "(20% con correo @duoc.cl, 0% en otro caso). Un VENDEDOR puede aplicar hasta 20%; un ADMIN, hasta 100%.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta pagada y stock descontado"),
        @ApiResponse(responseCode = "400", description = "Descuento fuera de rango, descuento mayor al permitido para el rol, o stock insuficiente"),
        @ApiResponse(responseCode = "401", description = "Falta el token o está vencido"),
        @ApiResponse(responseCode = "403", description = "La boleta pertenece a otro usuario"),
        @ApiResponse(responseCode = "404", description = "No existe una boleta con ese id"),
        @ApiResponse(responseCode = "409", description = "La boleta ya fue procesada")
    })
    @PatchMapping("/{id}/confirmar")
    public boletaRespuesta confirmar(
        @PathVariable Long id,
        @Valid @RequestBody confirmarBoletaDTO datos,
        @AuthenticationPrincipal Jwt jwt) {

        boleta existente = service.buscarPorId(id);
        exigirDueno(jwt, existente.getUsuario().getId());

        // Un cliente NO elige su descuento: lo fija el servidor
        // (20% si el correo es @duoc.cl, 0% en otro caso).
        if (!esPersonal(jwt)) {
            boolean esDuoc = existente.getUsuario().getCorreo()
                .toLowerCase().endsWith(CORREO_DUOC);

            datos = new confirmarBoletaDTO(
                esDuoc ? DESCUENTO_DUOC : BigDecimal.ZERO);
        }

        // Un vendedor tiene tope de descuento; solo el ADMIN puede pasar de ese tope
        if (esPersonal(jwt) && !esAdmin(jwt)
                && datos.descuentoPorcentaje().compareTo(DESCUENTO_MAX_VENDEDOR) > 0) {
            throw new IllegalArgumentException(
                "Un vendedor no puede aplicar más de "
                + DESCUENTO_MAX_VENDEDOR.toPlainString() + "% de descuento");
        }

        return convertir(service.confirmar(id, datos));
    }

}
