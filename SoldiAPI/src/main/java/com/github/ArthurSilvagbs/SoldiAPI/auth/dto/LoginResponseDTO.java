package com.github.ArthurSilvagbs.SoldiAPI.auth.dto;

public record LoginResponseDTO (
   String token,
   String refreshToken
) {
}
