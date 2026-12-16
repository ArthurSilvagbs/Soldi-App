package com.github.ArthurSilvagbs.SoldiAPI.fatura.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record FaturaResponseDTO(
   UUID idFatura,
   UUID idCartao,
   LocalDate dataVencimento,
   boolean paga,
   LocalDate dataPagamento,
   BigDecimal total,
   List<ItemFaturaResponseDTO> itens
) {
}
