
package tienda_backend.entidades;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productos")
public class producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Código de negocio (ej: JM001). Único; si no se envía se genera (P0001, P0002...)
    @Pattern(regexp = "^[A-Za-z][A-Za-z0-9-]{2,29}$",
             message = "El código debe empezar con una letra y tener entre 3 y 30 caracteres")
    @Column(unique = true, length = 30)
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @Size(max = 500, message = "La descripción admite hasta 500 caracteres")
    @Column(length = 500)
    private String descripcion;

    @Size(max = 500, message = "La URL de la imagen admite hasta 500 caracteres")
    @Column(length = 500)
    private String imagen;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    // Porcentaje de descuento de oferta (0 a 90). Si es mayor que 0 el producto aparece en Ofertas.
    @Min(value = 0, message = "El descuento no puede ser negativo")
    @Max(value = 90, message = "El descuento máximo es 90%")
    @Column(nullable = false, columnDefinition = "int default 0")
    private int descuento = 0;

    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(nullable = false)
    private int stock;

    // Cuando el stock es menor o igual a este valor el producto se marca como crítico
    @Min(value = 0, message = "El stock crítico no puede ser negativo")
    @Column(nullable = false, columnDefinition = "int default 5")
    private int stockCritico = 5;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private categoria categoria;

    @JsonIgnore
    @OneToMany(mappedBy = "producto")
    private List<detalleBoleta> detalles = new ArrayList<>();

    public producto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public int getDescuento() {
        return descuento;
    }

    public void setDescuento(int descuento) {
        this.descuento = descuento;
    }

    public int getStockCritico() {
        return stockCritico;
    }

    public void setStockCritico(int stockCritico) {
        this.stockCritico = stockCritico;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(categoria categoria) {
        this.categoria = categoria;
    }

    public List<detalleBoleta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<detalleBoleta> detalles) {
        this.detalles = detalles;
    }
}
