package com.github.ArthurSilvagbs.SoldiAPI.renda.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record RendaResponseDTO(
   UUID idRenda,
   UUID idUser,
   String nome,
   String descricao,
   BigDecimal valorLiquido,
   LocalDate mesReferencia,
   LocalDate mesFim,
   LocalDateTime createdAt,
   String tipo
) {
}
