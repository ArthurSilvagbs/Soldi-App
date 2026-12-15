package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaResponseDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RendaMapperTest {

   private final RendaMapper mapper = new RendaMapper();

   @Test
   void mapearParaRenda_deveCopiarCamposEAjustarMesParaODiaUm() {
      UUID idUser = UUID.randomUUID();
      RendaCreateDTO dto = new RendaCreateDTO("Salario", "Salario liquido", new BigDecimal("3500.50"), LocalDate.of(2026, 1, 31), null);

      Renda renda = mapper.mapearParaRenda(idUser, dto);

      assertThat(renda.getIdUser()).isEqualTo(idUser);
      assertThat(renda.getNome()).isEqualTo("Salario");
      assertThat(renda.getDescricao()).isEqualTo("Salario liquido");
      assertThat(renda.getValorLiquido()).isEqualTo(new BigDecimal("3500.50"));
      assertThat(renda.getMesReferencia()).isEqualTo(LocalDate.of(2026, 1, 1));
   }

   @Test
   void mapearParaResponse_deveCopiarCampos() {
      UUID idUser = UUID.randomUUID();
      Renda renda = new Renda(idUser, "Freela", "Projeto", new BigDecimal("800.00"), LocalDate.of(2026, 2, 1), null);

      RendaResponseDTO response = mapper.mapearParaResponse(renda);

      assertThat(response.idUser()).isEqualTo(idUser);
      assertThat(response.nome()).isEqualTo("Freela");
      assertThat(response.descricao()).isEqualTo("Projeto");
      assertThat(response.valorLiquido()).isEqualTo(new BigDecimal("800.00"));
      assertThat(response.mesReferencia()).isEqualTo(LocalDate.of(2026, 2, 1));
   }
}
