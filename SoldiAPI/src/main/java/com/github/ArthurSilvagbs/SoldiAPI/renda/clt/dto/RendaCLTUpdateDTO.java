package com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RendaCLTUpdateDTO(

    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres.")
    String nome,

    @NotBlank(message = "A descrição é obrigatória.")
    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    String descricao,

    @NotNull(message = "O mês de referência é obrigatório.")
    LocalDate mesReferencia,

    LocalDate mesFim,

    LocalDate aplicarAPartirDe,

    @NotNull(message = "O salário bruto é obrigatório.")
    @DecimalMin(value = "0.0", inclusive = false, message = "O salário bruto deve ser maior que zero.")
    @Digits(integer = 17, fraction = 2, message = "O campo salário bruto deve ter no máximo duas casas decimais.")
    BigDecimal salarioBruto,

    @DecimalMin(value = "0.0", message = "O campo bônus não pode ser negativo.")
    @Digits(integer = 17, fraction = 2, message = "O campo bônus deve ter no máximo duas casas decimais.")
    BigDecimal bonus,

    @DecimalMin(value = "0.0", message = "O campo vale-refeição não pode ser negativo.")
    @Digits(integer = 17, fraction = 2, message = "O campo vale-refeição deve ter no máximo duas casas decimais.")
    BigDecimal valeRefeicaoDia,

    @DecimalMin(value = "0.0", message = "O campo vale-transporte não pode ser negativo.")
    @Digits(integer = 17, fraction = 2, message = "O campo vale-transporte deve ter no máximo duas casas decimais.")
    BigDecimal valeTransporteDia,

    @DecimalMin(value = "0.0", message = "O campo outra ajuda de custo não pode ser negativo.")
    @Digits(integer = 17, fraction = 2, message = "O campo outra ajuda de custo deve ter no máximo duas casas decimais.")
    BigDecimal outraAjudaDeCusto,

    @DecimalMin(value = "0.0", message = "O campo outros descontos não pode ser negativo.")
    @Digits(integer = 17, fraction = 2, message = "O campo outros descontos deve ter no máximo duas casas decimais.")
    BigDecimal outrosDescontos
) {
}
