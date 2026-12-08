package com.github.ArthurSilvagbs.SoldiAPI.renda.dto;

import java.math.BigDecimal;

/** Total de renda líquida em um mês (1 a 12). Montado direto pelo JPQL do RendaRepository. */
public record RendaTotalPorMesDTO(
   Integer mes,
   BigDecimal total
) {
}
