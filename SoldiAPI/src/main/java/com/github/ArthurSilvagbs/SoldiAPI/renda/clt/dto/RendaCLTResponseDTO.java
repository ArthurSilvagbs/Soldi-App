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
    LocalDate mesFim,
    BigDecimal salarioBruto,
    BigDecimal bonus,
    BigDecimal valeRefeicaoDia,
    BigDecimal valeTransporteDia,
    BigDecimal outraAjudaDeCusto,
    BigDecimal inss,
    BigDecimal irrf,
    BigDecimal descontoValeTransporte,
    BigDecimal outrosDescontos,
    BigDecimal valorLiquido,
    LocalDate mesCalculo,
    int diasUteis,
    BigDecimal valeRefeicaoNoMes,
    BigDecimal valeTransporteNoMes,
    BigDecimal valeRefeicaoAutomatico,
    BigDecimal valeTransporteAutomatico,
    BigDecimal ajusteValeRefeicao,
    BigDecimal ajusteValeTransporte,
    LocalDateTime createdAt
) {
}
