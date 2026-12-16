package com.github.ArthurSilvagbs.SoldiAPI.assinatura.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AssinaturaResponseDTO(
   UUID idAssinatura,
   UUID idCartao,
   UUID idCategoria,
   String descricao,
   BigDecimal valor,
   LocalDate proximaCobranca
) {
}
