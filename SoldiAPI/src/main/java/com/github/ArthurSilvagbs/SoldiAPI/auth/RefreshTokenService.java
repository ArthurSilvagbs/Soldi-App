package com.github.ArthurSilvagbs.SoldiAPI.auth;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.RefreshTokenInvalidoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Refresh token opaco (texto aleatório, não é JWT). O banco guarda só o hash.
 * Cada uso troca o token por um novo; reapresentar um token já usado derruba
 * todas as sessões do usuário, porque indica que ele foi copiado.
 */
@Service
public class RefreshTokenService {

   private static final int TAMANHO_EM_BYTES = 32;

   private final RefreshTokenRepository repository;
   private final Duration validade;
   private final SecureRandom random = new SecureRandom();

   public RefreshTokenService(
      RefreshTokenRepository repository,
      @Value("${app.refresh-token.validade:7d}") Duration validade
   ) {
      this.repository = repository;
      this.validade = validade;
   }

   public record Rotacao(UUID idUser, String novoToken) {
   }

   @Transactional
   public String criar(UUID idUser) {
      byte[] bytes = new byte[TAMANHO_EM_BYTES];
      random.nextBytes(bytes);
      String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

      repository.save(new RefreshToken(idUser, hash(token), LocalDateTime.now().plus(validade)));
      return token;
   }

   // noRollbackFor: a revogação por reuso precisa ser gravada mesmo respondendo erro.
   @Transactional(noRollbackFor = RefreshTokenInvalidoException.class)
   public Rotacao rotacionar(String token) {
      RefreshToken atual = repository.findByTokenHash(hash(token))
         .orElseThrow(RefreshTokenInvalidoException::new);
      LocalDateTime agora = LocalDateTime.now();

      if (repository.revogar(atual.getIdRefreshToken(), agora) == 0) {
         repository.revogarTodosDoUsuario(atual.getIdUser(), agora);
         throw new RefreshTokenInvalidoException();
      }

      if (atual.estaExpirado(agora)) {
         throw new RefreshTokenInvalidoException();
      }

      return new Rotacao(atual.getIdUser(), criar(atual.getIdUser()));
   }

   /** Idempotente: token desconhecido ou já revogado não é erro. */
   @Transactional
   public void revogar(String token) {
      repository.findByTokenHash(hash(token))
         .ifPresent(atual -> repository.revogar(atual.getIdRefreshToken(), LocalDateTime.now()));
   }

   private String hash(String token) {
      try {
         byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
         return HexFormat.of().formatHex(digest);
      } catch (NoSuchAlgorithmException e) {
         throw new IllegalStateException("SHA-256 indisponível.", e);
      }
   }
}
