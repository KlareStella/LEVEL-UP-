package tienda_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tienda_backend.entidades.tokenRefresco;

public interface tokenRefrescoRepository
        extends JpaRepository<tokenRefresco, String> {

    // Cierra todas las sesiones de un usuario (se usa si se reutiliza un refresh token ya rotado)
    @Modifying
    @Query("UPDATE tokenRefresco t SET t.revocado = true WHERE t.usuarioId = :usuarioId")
    int revocarTodos(@Param("usuarioId") Long usuarioId);
}
