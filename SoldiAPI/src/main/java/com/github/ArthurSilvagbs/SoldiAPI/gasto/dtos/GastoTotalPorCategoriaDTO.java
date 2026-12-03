package com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos;

import java.math.BigDecimal;
import java.util.UUID;

/** Total gasto em uma categoria num período. Montado direto pelo JPQL do GastoRepository. */
public record GastoTotalPorCategoriaDTO(
   UUID idCategoria,
   String nomeCategoria,
   BigDecimal total
) {
}
