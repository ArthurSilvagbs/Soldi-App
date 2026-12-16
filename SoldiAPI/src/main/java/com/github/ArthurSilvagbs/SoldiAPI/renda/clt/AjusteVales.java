package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public record AjusteVales(
        @Column(name = "vale_refeicao", precision = 19, scale = 2) BigDecimal valeRefeicao,
        @Column(name = "vale_transporte", precision = 19, scale = 2) BigDecimal valeTransporte
) {
}
