package com.github.ArthurSilvagbs.SoldiAPI.gasto;

import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoResponseDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GastoMapperTest {

   private final GastoMapper mapper = new GastoMapper();

   @Test
   void mapearParaGasto_deveCopiarCampos() {
      UUID idUser = UUID.randomUUID();
      UUID idCategoria = UUID.randomUUID();
      GastoCreateDTO dto = new GastoCreateDTO(idCategoria, "Mercado", new BigDecimal("150.50"), LocalDate.of(2026, 1, 10));

      Gasto gasto = mapper.mapearParaGasto(idUser, dto);

      assertThat(gasto.getIdUser()).isEqualTo(idUser);
      assertThat(gasto.getIdCategoria()).isEqualTo(idCategoria);
      assertThat(gasto.getDescricao()).isEqualTo("Mercado");
      assertThat(gasto.getValor()).isEqualTo(new BigDecimal("150.50"));
      assertThat(gasto.getData()).isEqualTo(LocalDate.of(2026, 1, 10));
   }

   @Test
   void mapearParaResponse_deveCopiarCampos() {
      UUID idUser = UUID.randomUUID();
      UUID idCategoria = UUID.randomUUID();
      Gasto gasto = new Gasto(idUser, idCategoria, "Lazer", new BigDecimal("80.00"), LocalDate.of(2026, 2, 1));

      GastoResponseDTO response = mapper.mapearParaResponse(gasto);

      assertThat(response.idUser()).isEqualTo(idUser);
      assertThat(response.idCategoria()).isEqualTo(idCategoria);
      assertThat(response.descricao()).isEqualTo("Lazer");
      assertThat(response.valor()).isEqualTo(new BigDecimal("80.00"));
      assertThat(response.data()).isEqualTo(LocalDate.of(2026, 2, 1));
   }
}
