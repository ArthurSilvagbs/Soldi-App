package com.github.ArthurSilvagbs.SoldiAPI.exceptions;

public class RefreshTokenInvalidoException extends RuntimeException {
   public RefreshTokenInvalidoException() {
      super("Refresh token inválido ou expirado. Faça login novamente.");
   }
}
