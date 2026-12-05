package com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto;

import java.math.BigDecimal;

public record EvolucaoMensalResponseDTO(
   int mes,
   BigDecimal receitas,
   BigDecimal despesas,
   BigDecimal saldo
) {
}
