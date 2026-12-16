package com.github.ArthurSilvagbs.SoldiAPI.cartao.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CartaoResponseDTO(
   UUID idCartao,
   UUID idUser,
   String nome,
   BigDecimal limite,
   Integer diaFechamento,
   Integer diaVencimento,
   String cor,
   LocalDateTime createdAt
) {
}
