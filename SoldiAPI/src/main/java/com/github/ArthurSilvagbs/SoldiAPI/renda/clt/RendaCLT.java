package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import com.github.ArthurSilvagbs.SoldiAPI.renda.DiasUteis;
import com.github.ArthurSilvagbs.SoldiAPI.renda.Renda;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "renda_clt")
@NoArgsConstructor
@Getter
@Setter
public class RendaCLT extends Renda {

    private static final BigDecimal PARTE_DO_SALARIO_NO_VALE_TRANSPORTE = new BigDecimal("0.06");

    @Column(name = "salario_bruto", precision = 19, scale = 2, nullable = false)
    private BigDecimal salarioBruto;

    @Column(name = "bonus", precision = 19, scale = 2, nullable = false)
    private BigDecimal bonus;

    @Column(name = "vale_refeicao_dia", precision = 19, scale = 2, nullable = false)
    private BigDecimal valeRefeicaoDia;

    @Column(name = "vale_transporte_dia", precision = 19, scale = 2, nullable = false)
    private BigDecimal valeTransporteDia;

    @Column(name = "outra_ajuda_de_custo", precision = 19, scale = 2, nullable = false)
    private BigDecimal outraAjudaDeCusto;

    @Column(name = "inss", precision = 19, scale = 2, nullable = false)
    private BigDecimal inss;

    @Column(name = "irrf", precision = 19, scale = 2, nullable = false)
    private BigDecimal irrf;

    @Column(name = "outros_descontos", precision = 19, scale = 2, nullable = false)
    private BigDecimal outrosDescontos;

    @ElementCollection
    @CollectionTable(name = "renda_clt_ajuste", joinColumns = @JoinColumn(name = "id_renda"))
    @MapKeyColumn(name = "mes")
    private Map<LocalDate, AjusteVales> ajustes = new HashMap<>();

    public RendaCLT(
            UUID idUser,
            String nome,
            String descricao,
            LocalDate mesReferencia,
            LocalDate mesFim,
            BigDecimal salarioBruto,
            BigDecimal bonus,
            BigDecimal valeRefeicaoDia,
            BigDecimal valeTransporteDia,
            BigDecimal outraAjudaDeCusto,
            BigDecimal outrosDescontos
    ) {
        super(idUser, nome, descricao, null, mesReferencia, mesFim);
        this.salarioBruto = salarioBruto;
        this.bonus = bonus;
        this.valeRefeicaoDia = valeRefeicaoDia;
        this.valeTransporteDia = valeTransporteDia;
        this.outraAjudaDeCusto = outraAjudaDeCusto;
        this.outrosDescontos = outrosDescontos;
    }

    @Override
    public BigDecimal liquidoDoMes(YearMonth mes) {
        return salarioBruto
                .add(bonus)
                .add(valeRefeicaoDoMes(mes))
                .add(valeTransporteDoMes(mes))
                .add(outraAjudaDeCusto)
                .subtract(inss)
                .subtract(irrf)
                .subtract(descontoValeTransporteDoMes(mes))
                .subtract(outrosDescontos);
    }

    public BigDecimal valeRefeicaoDoMes(YearMonth mes) {
        AjusteVales ajuste = ajusteDoMes(mes);
        if (ajuste != null && ajuste.valeRefeicao() != null) {
            return ajuste.valeRefeicao();
        }
        return valeRefeicaoAutomatico(mes);
    }

    public BigDecimal valeTransporteDoMes(YearMonth mes) {
        AjusteVales ajuste = ajusteDoMes(mes);
        if (ajuste != null && ajuste.valeTransporte() != null) {
            return ajuste.valeTransporte();
        }
        return valeTransporteAutomatico(mes);
    }

    public BigDecimal valeRefeicaoAutomatico(YearMonth mes) {
        return valeRefeicaoDia.multiply(BigDecimal.valueOf(DiasUteis.contar(mes)));
    }

    public BigDecimal valeTransporteAutomatico(YearMonth mes) {
        return valeTransporteDia.multiply(BigDecimal.valueOf(DiasUteis.contar(mes)));
    }

    public AjusteVales ajusteDoMes(YearMonth mes) {
        return ajustes.get(mes.atDay(1));
    }

    public void ajustarVales(YearMonth mes, BigDecimal valeRefeicao, BigDecimal valeTransporte) {
        if (valeRefeicao == null && valeTransporte == null) {
            ajustes.remove(mes.atDay(1));
            return;
        }
        ajustes.put(mes.atDay(1), new AjusteVales(valeRefeicao, valeTransporte));
    }

    public BigDecimal descontoValeTransporteDoMes(YearMonth mes) {
        BigDecimal limite = salarioBruto.multiply(PARTE_DO_SALARIO_NO_VALE_TRANSPORTE).setScale(2, RoundingMode.DOWN);
        return limite.min(valeTransporteDoMes(mes));
    }
}
