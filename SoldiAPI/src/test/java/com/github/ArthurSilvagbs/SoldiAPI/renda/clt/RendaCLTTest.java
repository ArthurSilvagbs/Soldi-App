package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RendaCLTTest {

    private RendaCLT renda(String salario, String refeicaoDia, String transporteDia, LocalDate mesFim) {
        RendaCLT renda = new RendaCLT(UUID.randomUUID(), "Salario", "CLT", LocalDate.of(2026, 9, 1), mesFim,
                new BigDecimal(salario), BigDecimal.ZERO, new BigDecimal(refeicaoDia), new BigDecimal(transporteDia),
                BigDecimal.ZERO, BigDecimal.ZERO);
        renda.setInss(BigDecimal.ZERO);
        renda.setIrrf(BigDecimal.ZERO);
        return renda;
    }

    @Test
    void valesAcompanhamOsDiasUteisDeCadaMes() {
        RendaCLT renda = renda("2000.00", "33.85", "22.00", null);

        assertThat(renda.valeRefeicaoDoMes(YearMonth.of(2026, 9))).isEqualByComparingTo("710.85");
        assertThat(renda.valeRefeicaoDoMes(YearMonth.of(2026, 11))).isEqualByComparingTo("643.15");
        assertThat(renda.liquidoDoMes(YearMonth.of(2026, 9))).isEqualByComparingTo("3052.85");
        assertThat(renda.liquidoDoMes(YearMonth.of(2026, 11))).isEqualByComparingTo("2941.15");
    }

    @Test
    void descontoDeTransporteNaoPassaDoValeNemDeSeisPorCento() {
        assertThat(renda("2000.00", "0", "22.00", null).descontoValeTransporteDoMes(YearMonth.of(2026, 9)))
                .isEqualByComparingTo("120.00");
        assertThat(renda("2000.00", "0", "4.00", null).descontoValeTransporteDoMes(YearMonth.of(2026, 9)))
                .isEqualByComparingTo("84.00");
    }

    @Test
    void mesDeCalculoFicaDentroDoPeriodoDaRenda() {
        RendaCLT renda = renda("2000.00", "0", "0", LocalDate.of(2026, 11, 1));

        assertThat(renda.mesDeCalculo(YearMonth.of(2026, 1))).isEqualTo(YearMonth.of(2026, 9));
        assertThat(renda.mesDeCalculo(YearMonth.of(2026, 10))).isEqualTo(YearMonth.of(2026, 10));
        assertThat(renda.mesDeCalculo(YearMonth.of(2027, 1))).isEqualTo(YearMonth.of(2026, 11));
    }
}
