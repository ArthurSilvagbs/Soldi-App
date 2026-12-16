package com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

public record AjusteValesDTO(
    @DecimalMin(value = "0.0", message = "O campo vale-refeição não pode ser negativo.")
    @Digits(integer = 17, fraction = 2, message = "O campo vale-refeição deve ter no máximo duas casas decimais.")
    BigDecimal valeRefeicao,

    @DecimalMin(value = "0.0", message = "O campo vale-transporte não pode ser negativo.")
    @Digits(integer = 17, fraction = 2, message = "O campo vale-transporte deve ter no máximo duas casas decimais.")
    BigDecimal valeTransporte
) {
}
