package com.github.ArthurSilvagbs.SoldiAPI.auth;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "refresh_token")
@NoArgsConstructor
@Getter
public class RefreshToken {

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   @Column(name = "id_refresh_token")
   private UUID idRefreshToken;

   @Column(name = "id_user", nullable = false, updatable = false)
   private UUID idUser;

   @Column(name = "token_hash", nullable = false, unique = true, length = 64)
   private String tokenHash;

   @Column(name = "expires_at", nullable = false)
   private LocalDateTime expiresAt;

   @Column(name = "revoked_at")
   private LocalDateTime revokedAt;

   @CreationTimestamp
   @Column(name = "created_at", updatable = false)
   private LocalDateTime createdAt;

   public RefreshToken(UUID idUser, String tokenHash, LocalDateTime expiresAt) {
      this.idUser = idUser;
      this.tokenHash = tokenHash;
      this.expiresAt = expiresAt;
   }

   public boolean estaExpirado(LocalDateTime agora) {
      return !expiresAt.isAfter(agora);
   }
}
