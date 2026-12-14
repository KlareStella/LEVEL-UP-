
package tienda_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tienda_backend.entidades.producto;
import tienda_backend.entidades.categoria;
import tienda_backend.repository.productoRepository;
import tienda_backend.repository.categoriaRepository;

import java.math.BigDecimal;
import java.util.List;
import tienda_backend.exception.conflictoException;
import tienda_backend.exception.recursoNoEncontradoException;

@Service
public class productoService {

    private final productoRepository repository;
    private final categoriaRepository categoriaRepo;

    public productoService(
        productoRepository repository,
        categoriaRepository categoriaRepo
    ) {
        this.repository = repository;
        this.categoriaRepo = categoriaRepo;
    }

    @Transactional(readOnly = true)
    public List<producto> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public producto buscarPorId(Long id) {
        return repository.findById(id)
        .orElseThrow(() ->
            new recursoNoEncontradoException(
                "Producto no encontrado: " + id
            )
        );
        

    }

    @Transactional(readOnly = true)
    public List<producto> buscarPorNombre(String nombre) {
        return repository.findByNombreContainingIgnoreCase(nombre);
    }

    @Transactional(readOnly = true)
    public List<producto> buscarPorCategoria(Long categoriaId) {
        return repository.findByCategoria_Id(categoriaId);
    }

    // La referencia puede ser el id numérico (12) o el código de negocio (JM001)
    @Transactional(readOnly = true)
    public producto buscarPorReferencia(String referencia) {

        if (referencia != null && referencia.matches("[0-9]{1,18}")) {
            return buscarPorId(Long.parseLong(referencia));
        }

        return repository.findByCodigoIgnoreCase(
                referencia == null ? "" : referencia.trim())
            .orElseThrow(() ->
                new recursoNoEncontradoException(
                    "Producto no encontrado: " + referencia
                )
            );
    }

    private void validar(producto datos) {

        if (datos.getNombre() == null ||
            datos.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                "El nombre del producto es obligatorio"
            );
        }

        if (datos.getPrecio() == null ||
            datos.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "El precio debe ser mayor que cero"
            );
        }

        if (datos.getStock() < 0) {
            throw new IllegalArgumentException(
                "El stock no puede ser negativo"
            );
        }

        if (datos.getStockCritico() < 0) {
            throw new IllegalArgumentException(
                "El stock crítico no puede ser negativo"
            );
        }

        if (datos.getDescuento() < 0 || datos.getDescuento() > 90) {
            throw new IllegalArgumentException(
                "El descuento debe estar entre 0 y 90"
            );
        }

        if (datos.getCategoria() == null ||
            datos.getCategoria().getId() == null) {
            throw new IllegalArgumentException(
                "La categoría es obligatoria"
            );
        }
    }

    private categoria obtenerCategoria(Long id) {
        return categoriaRepo.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Categoría no encontrada: " + id
                )
            );
    }

    @Transactional
    public producto guardar(producto nuevo) {

        validar(nuevo);

        categoria categoriaExistente = obtenerCategoria(
            nuevo.getCategoria().getId()
        );

        // Código de negocio: se normaliza y debe ser único
        if (nuevo.getCodigo() != null && nuevo.getCodigo().isBlank()) {
            nuevo.setCodigo(null);
        }

        if (nuevo.getCodigo() != null) {
            nuevo.setCodigo(nuevo.getCodigo().trim().toUpperCase());

            if (repository.existsByCodigoIgnoreCase(nuevo.getCodigo())) {
                throw new conflictoException(
                    "Ya existe un producto con el código " + nuevo.getCodigo()
                );
            }
        }

        nuevo.setId(null);
        nuevo.setCategoria(categoriaExistente);

        producto guardado = repository.save(nuevo);

        // Sin código enviado: se genera uno a partir del id (P0001, P0002...)
        if (guardado.getCodigo() == null && guardado.getId() != null) {
            guardado.setCodigo(String.format("P%04d", guardado.getId()));
            guardado = repository.save(guardado);
        }

        return guardado;
    }

    @Transactional
    public producto actualizar(Long id, producto datos) {

        validar(datos);

        producto existente = buscarPorId(id);

        categoria categoriaExistente = obtenerCategoria(
            datos.getCategoria().getId()
        );

        // El código no cambia una vez creado
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setImagen(datos.getImagen());
        existente.setPrecio(datos.getPrecio());
        existente.setDescuento(datos.getDescuento());
        existente.setStock(datos.getStock());
        existente.setStockCritico(datos.getStockCritico());
        existente.setCategoria(categoriaExistente);

        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        producto existente = buscarPorId(id);
        repository.delete(existente);
    }
}
