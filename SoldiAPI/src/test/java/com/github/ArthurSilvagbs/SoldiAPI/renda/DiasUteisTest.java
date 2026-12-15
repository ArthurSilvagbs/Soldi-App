package com.github.ArthurSilvagbs.SoldiAPI.renda;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.YearMonth;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DiasUteisTest {

   @ParameterizedTest
   @CsvSource({
         "2026-09, 21",
         "2026-11, 19",
         "2027-11, 20",
         "2026-04, 20",
         "2027-03, 22",
         "2023-11, 20",
         "2026-02, 20",
         "2026-12, 22"
   })
   void contaDiasDeSegundaASextaSemFeriadosNacionais(YearMonth mes, int esperado) {
      assertThat(DiasUteis.contar(mes)).isEqualTo(esperado);
   }
}
