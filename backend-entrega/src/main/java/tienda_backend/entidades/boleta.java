
package tienda_backend.entidades;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boletas")
public class boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @NotNull(message = "El total es obligatorio")
    @DecimalMin(value = "0.0")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(nullable = false)
    private String estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private usuario usuario;

    @Column(precision = 5, scale = 2)
    private BigDecimal descuentoPorcentaje = BigDecimal.ZERO;

    // Datos de despacho (se registran al crear la boleta)
    @Column(length = 200)
    private String despachoCalle;

    @Column(length = 50)
    private String despachoDepartamento;

    @Column(length = 100)
    private String despachoRegion;

    @Column(length = 100)
    private String despachoComuna;

    @Column(length = 300)
    private String despachoIndicaciones;

    @JsonIgnore
    @OneToMany(
        mappedBy = "boleta",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<detalleBoleta> detalles = new ArrayList<>();

    public boleta() {
        this.fecha = LocalDateTime.now();
        this.total = BigDecimal.ZERO;
        this.estado = "PENDIENTE";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(usuario usuario) {
        this.usuario = usuario;
    }

    public List<detalleBoleta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<detalleBoleta> detalles) {
        this.detalles = detalles;
    }

    public void agregarDetalle(detalleBoleta detalle) {
        detalles.add(detalle);
        detalle.setBoleta(this);
    }
    public BigDecimal getDescuentoPorcentaje() {
    return descuentoPorcentaje;
    }

    public String getDespachoCalle() { return despachoCalle; }
    public void setDespachoCalle(String v) { this.despachoCalle = v; }

    public String getDespachoDepartamento() { return despachoDepartamento; }
    public void setDespachoDepartamento(String v) { this.despachoDepartamento = v; }

    public String getDespachoRegion() { return despachoRegion; }
    public void setDespachoRegion(String v) { this.despachoRegion = v; }

    public String getDespachoComuna() { return despachoComuna; }
    public void setDespachoComuna(String v) { this.despachoComuna = v; }

    public String getDespachoIndicaciones() { return despachoIndicaciones; }
    public void setDespachoIndicaciones(String v) { this.despachoIndicaciones = v; }

    public void setDescuentoPorcentaje(BigDecimal descuentoPorcentaje) {
    this.descuentoPorcentaje = descuentoPorcentaje;
    }
}
