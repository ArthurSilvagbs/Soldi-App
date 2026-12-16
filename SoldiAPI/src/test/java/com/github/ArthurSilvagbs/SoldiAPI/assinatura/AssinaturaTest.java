package com.github.ArthurSilvagbs.SoldiAPI.assinatura;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AssinaturaTest {

   @Test
   void avancarCobranca_noDia31_deveUsarOUltimoDiaEVoltarAoDia31() {
      Assinatura assinatura = new Assinatura(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
         "Netflix", new BigDecimal("39.90"), 31, LocalDate.of(2027, 1, 31));

      assinatura.avancarCobranca();
      assertThat(assinatura.getProximaCobranca()).isEqualTo(LocalDate.of(2027, 2, 28));

      assinatura.avancarCobranca();
      assertThat(assinatura.getProximaCobranca()).isEqualTo(LocalDate.of(2027, 3, 31));
   }
}
