package tienda_backend.entidades;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Registro de cada refresh token emitido (se guarda su "jti", no el token).
 * Permite rotarlo: cada renovación revoca el token usado y emite uno nuevo,
 * y si alguien reutiliza un token ya revocado se cierran todas las sesiones del usuario.
 */
@Entity
@Table(name = "tokens_refresco")
public class tokenRefresco {

    @Id
    @Column(length = 64)
    private String id; // jti del JWT

    @Column(nullable = false)
    private Long usuarioId;

    @Column(nullable = false)
    private Instant expira;

    @Column(nullable = false)
    private boolean revocado = false;

    public tokenRefresco() {
    }

    public tokenRefresco(String id, Long usuarioId, Instant expira) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.expira = expira;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public Instant getExpira() { return expira; }
    public void setExpira(Instant expira) { this.expira = expira; }

    public boolean isRevocado() { return revocado; }
    public void setRevocado(boolean revocado) { this.revocado = revocado; }
}
