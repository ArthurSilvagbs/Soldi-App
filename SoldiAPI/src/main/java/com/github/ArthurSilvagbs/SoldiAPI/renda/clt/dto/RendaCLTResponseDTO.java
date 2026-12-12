package com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record RendaCLTResponseDTO(
    UUID idRenda,
    String nome,
    String descricao,
    LocalDate mesReferencia,
    BigDecimal salarioBruto,
    BigDecimal bonus,
    BigDecimal valeRefeicao,
    BigDecimal valeTransporte,
    BigDecimal outraAjudaDeCusto,
    BigDecimal inss,
    BigDecimal irrf,
    BigDecimal descontoValeTransporte,
    BigDecimal outrosDescontos,
    BigDecimal valorLiquido,
    LocalDateTime createdAt
) {
}
