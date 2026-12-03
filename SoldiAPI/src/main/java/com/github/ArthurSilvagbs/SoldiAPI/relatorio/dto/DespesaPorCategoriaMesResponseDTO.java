package com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DespesaPorCategoriaMesResponseDTO(
   UUID idCategoria,
   String nomeCategoria,
   BigDecimal total
) {
}
