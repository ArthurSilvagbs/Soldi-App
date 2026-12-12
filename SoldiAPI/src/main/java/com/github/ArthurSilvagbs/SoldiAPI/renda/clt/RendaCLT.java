package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import com.github.ArthurSilvagbs.SoldiAPI.renda.Renda;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "renda_clt")
@NoArgsConstructor
@Getter
@Setter
public class RendaCLT extends Renda {

    @Column(name = "salario_bruto", precision = 19, scale = 2, nullable = false)
    private BigDecimal salarioBruto;

    @Column(name = "bonus", precision = 19, scale = 2, nullable = false)
    private BigDecimal bonus;

    @Column(name = "vale_refeicao", precision = 19, scale = 2, nullable = false)
    private BigDecimal valeRefeicao;

    @Column(name = "vale_transporte", precision = 19, scale = 2, nullable = false)
    private BigDecimal valeTransporte;

    @Column(name = "outra_ajuda_de_custo", precision = 19, scale = 2, nullable = false)
    private BigDecimal outraAjudaDeCusto;

    @Column(name = "inss", precision = 19, scale = 2, nullable = false)
    private BigDecimal inss;

    @Column(name = "irrf", precision = 19, scale = 2, nullable = false)
    private BigDecimal irrf;

    @Column(name = "desconto_vale_transporte", precision = 19, scale = 2, nullable = false)
    private BigDecimal descontoValeTransporte;

    @Column(name = "outros_descontos", precision = 19, scale = 2, nullable = false)
    private BigDecimal outrosDescontos;

    /** Os descontos e o valor líquido são preenchidos pelo RendaCLTService. */
    public RendaCLT(
            UUID idUser,
            String nome,
            String descricao,
            LocalDate mesReferencia,
            BigDecimal salarioBruto,
            BigDecimal bonus,
            BigDecimal valeRefeicao,
            BigDecimal valeTransporte,
            BigDecimal outraAjudaDeCusto,
            BigDecimal outrosDescontos
    ) {
        super(idUser, nome, descricao, null, mesReferencia);
        this.salarioBruto = salarioBruto;
        this.bonus = bonus;
        this.valeRefeicao = valeRefeicao;
        this.valeTransporte = valeTransporte;
        this.outraAjudaDeCusto = outraAjudaDeCusto;
        this.outrosDescontos = outrosDescontos;
    }
}
