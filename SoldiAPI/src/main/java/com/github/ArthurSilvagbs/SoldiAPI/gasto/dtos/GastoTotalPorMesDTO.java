package com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos;

import java.math.BigDecimal;

/** Total gasto em um mês (1 a 12). Montado direto pelo JPQL do GastoRepository. */
public record GastoTotalPorMesDTO(
   Integer mes,
   BigDecimal total
) {
}
