package ec.com.textilpadilla.sistema.security.repository;

import ec.com.textilpadilla.sistema.security.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"usuario", "usuario.rol"})
    Optional<RefreshToken> findByTokenAndRevokedFalse(String token);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true, r.revokedAt = :now WHERE r.usuario.id = :userId AND r.revoked = false")
    void revokeAllByUsuarioId(@Param("userId") int userId, @Param("now") LocalDateTime now);

    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.expiresAt < :cutoff")
    int deleteExpiredBefore(@Param("cutoff") LocalDateTime cutoff);

    long countByUsuarioIdAndRevokedFalseAndExpiresAtAfter(int userId, LocalDateTime now);
}
