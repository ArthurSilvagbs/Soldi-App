package com.github.ArthurSilvagbs.SoldiAPI.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

   Optional<RefreshToken> findByTokenHash(String tokenHash);

   /** Devolve 0 quando o token já estava revogado, mesmo com chamadas simultâneas. */
   @Modifying
   @Query("update RefreshToken r set r.revokedAt = :agora where r.idRefreshToken = :id and r.revokedAt is null")
   int revogar(@Param("id") UUID id, @Param("agora") LocalDateTime agora);

   @Modifying
   @Query("update RefreshToken r set r.revokedAt = :agora where r.idUser = :idUser and r.revokedAt is null")
   int revogarTodosDoUsuario(@Param("idUser") UUID idUser, @Param("agora") LocalDateTime agora);
}
