package com.github.ArthurSilvagbs.SoldiAPI.fatura.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ItemFaturaResponseDTO(
   UUID idItemFatura,
   UUID idFatura,
   UUID idCompra,
   UUID idCategoria,
   String descricao,
   BigDecimal valor,
   LocalDate dataCompra,
   Integer numeroParcela,
   Integer totalParcelas,
   boolean assinatura
) {
}
