package com.github.ArthurSilvagbs.SoldiAPI.relatorio;

import com.github.ArthurSilvagbs.SoldiAPI.gasto.GastoService;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoTotalPorCategoriaDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoTotalPorMesDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.DespesaPorCategoriaMesResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.EvolucaoMensalResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.ResumoDespesasMesResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.ResumoReceitasMesResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.RendaService;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RelatorioServiceTest {

   @Mock
   private GastoService gastoService;

   @Mock
   private RendaService rendaService;

   @InjectMocks
   private RelatorioService service;

   private final UUID idUser = UUID.randomUUID();
   private final JWTUserData userData = new JWTUserData(idUser, "arthur@email.com", "USER");

   @Test
   void resumoDespesasMesAtual_deveSomarGastosDoMesCorrenteDoUsuario() {
      when(gastoService.somaGastoMesAtual(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(new BigDecimal("230.00"));

      ResumoDespesasMesResponseDTO response = service.resumoDespesasMesAtual(userData);

      assertThat(response.valor()).isEqualByComparingTo("230.00");
   }

   @Test
   void resumoDespesasMesAtual_deveConsultarDoDiaUmDoMesAteODiaUmDoMesSeguinte() {
      when(gastoService.somaGastoMesAtual(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(BigDecimal.ZERO);

      service.resumoDespesasMesAtual(userData);

      YearMonth mes = YearMonth.now();
      verify(gastoService).somaGastoMesAtual(mes.atDay(1), mes.plusMonths(1).atDay(1), idUser);
   }

   @Test
   void resumoDespesasMesAtual_mesSemGastos_deveRetornarZero() {
      when(gastoService.somaGastoMesAtual(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(BigDecimal.ZERO);

      ResumoDespesasMesResponseDTO response = service.resumoDespesasMesAtual(userData);

      assertThat(response.valor()).isEqualByComparingTo(BigDecimal.ZERO);
   }

   // ---------- receitas do mês atual ----------

   @Test
   void resumoReceitasMesResponseDTO_deveSomarRendasDoMesCorrenteDoUsuario() {
      when(rendaService.somaRendaDoMes(any(LocalDate.class), eq(idUser)))
         .thenReturn(new BigDecimal("4200.00"));

      ResumoReceitasMesResponseDTO response = service.resumoReceitasMesResponseDTO(userData);

      assertThat(response.valor()).isEqualByComparingTo("4200.00");
   }

   @Test
   void resumoReceitasMesResponseDTO_deveConsultarOMesCorrente() {
      when(rendaService.somaRendaDoMes(any(LocalDate.class), eq(idUser)))
         .thenReturn(BigDecimal.ZERO);

      service.resumoReceitasMesResponseDTO(userData);

      verify(rendaService).somaRendaDoMes(YearMonth.now().atDay(1), idUser);
   }

   @Test
   void resumoReceitasMesResponseDTO_mesSemRenda_deveRetornarZero() {
      when(rendaService.somaRendaDoMes(any(LocalDate.class), eq(idUser)))
         .thenReturn(BigDecimal.ZERO);

      ResumoReceitasMesResponseDTO response = service.resumoReceitasMesResponseDTO(userData);

      assertThat(response.valor()).isEqualByComparingTo(BigDecimal.ZERO);
   }

   // ---------- despesas por categoria ----------

   @Test
   void resumoDespesasPorCategoria_deveMapearTotaisDoMesEscolhido() {
      UUID idMercado = UUID.randomUUID();
      UUID idLazer = UUID.randomUUID();
      when(gastoService.totalPorCategoriaNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of(
            new GastoTotalPorCategoriaDTO(idLazer, "Lazer", new BigDecimal("200.00")),
            new GastoTotalPorCategoriaDTO(idMercado, "Mercado", new BigDecimal("150.50"))));

      List<DespesaPorCategoriaMesResponseDTO> response = service.resumoDespesasPorCategoria(3, 2026, userData);

      assertThat(response).containsExactly(
         new DespesaPorCategoriaMesResponseDTO(idLazer, "Lazer", new BigDecimal("200.00")),
         new DespesaPorCategoriaMesResponseDTO(idMercado, "Mercado", new BigDecimal("150.50")));
   }

   @Test
   void resumoDespesasPorCategoria_deveConsultarDoDiaUmDoMesEscolhidoAteODiaUmDoMesSeguinte() {
      when(gastoService.totalPorCategoriaNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of());

      service.resumoDespesasPorCategoria(3, 2026, userData);

      verify(gastoService).totalPorCategoriaNoPeriodo(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 4, 1), idUser);
   }

   @Test
   void resumoDespesasPorCategoria_dezembro_deveVirarOAnoNoLimiteSuperior() {
      when(gastoService.totalPorCategoriaNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of());

      service.resumoDespesasPorCategoria(12, 2026, userData);

      verify(gastoService).totalPorCategoriaNoPeriodo(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1), idUser);
   }

   @Test
   void resumoDespesasPorCategoria_mesSemGastos_deveRetornarListaVazia() {
      when(gastoService.totalPorCategoriaNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of());

      assertThat(service.resumoDespesasPorCategoria(3, 2026, userData)).isEmpty();
   }

   @ParameterizedTest
   @ValueSource(ints = {-1, 0, 13})
   void resumoDespesasPorCategoria_mesInvalido_deveLancarValorInvalido(int mesInvalido) {
      assertThatThrownBy(() -> service.resumoDespesasPorCategoria(mesInvalido, 2026, userData))
         .isInstanceOf(ValorInvalidoException.class);

      verifyNoInteractions(gastoService);
   }

   @ParameterizedTest
   @ValueSource(ints = {-2026, 1999, 2101})
   void resumoDespesasPorCategoria_anoInvalido_deveLancarValorInvalido(int anoInvalido) {
      assertThatThrownBy(() -> service.resumoDespesasPorCategoria(3, anoInvalido, userData))
         .isInstanceOf(ValorInvalidoException.class);

      verifyNoInteractions(gastoService);
   }

   // ---------- despesas anual por categoria ----------

   @Test
   void resumoDespesasAnualPorCategoria_deveConsultarDeJaneiroAteJaneiroDoAnoSeguinte() {
      when(gastoService.totalPorCategoriaNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of());

      service.resumoDespesasAnualPorCategoria(2026, userData);

      verify(gastoService).totalPorCategoriaNoPeriodo(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1), idUser);
   }

   @Test
   void resumoDespesasAnualPorCategoria_deveMapearTotais() {
      UUID idLazer = UUID.randomUUID();
      when(gastoService.totalPorCategoriaNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of(new GastoTotalPorCategoriaDTO(idLazer, "Lazer", new BigDecimal("200.00"))));

      List<DespesaPorCategoriaMesResponseDTO> response = service.resumoDespesasAnualPorCategoria(2026, userData);

      assertThat(response).containsExactly(
         new DespesaPorCategoriaMesResponseDTO(idLazer, "Lazer", new BigDecimal("200.00")));
   }

   @ParameterizedTest
   @ValueSource(ints = {-2026, 1999, 2101})
   void resumoDespesasAnualPorCategoria_anoInvalido_deveLancarValorInvalido(int anoInvalido) {
      assertThatThrownBy(() -> service.resumoDespesasAnualPorCategoria(anoInvalido, userData))
         .isInstanceOf(ValorInvalidoException.class);

      verifyNoInteractions(gastoService);
   }

   // ---------- evolução anual ----------

   @Test
   void evolucaoAnual_deveRetornarDozeMesesComZerosNosMesesSemMovimento() {
      when(gastoService.totalPorMesNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of(new GastoTotalPorMesDTO(1, new BigDecimal("100.00"))));
      when(rendaService.somaRendaDoMes(any(LocalDate.class), eq(idUser)))
         .thenAnswer(chamada -> switch (chamada.<LocalDate>getArgument(0).getMonthValue()) {
            case 1 -> new BigDecimal("300.00");
            case 3 -> new BigDecimal("50.00");
            default -> BigDecimal.ZERO;
         });

      List<EvolucaoMensalResponseDTO> evolucao = service.evolucaoAnual(2024, userData);

      assertThat(evolucao).extracting(EvolucaoMensalResponseDTO::mes)
         .containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);
      EvolucaoMensalResponseDTO janeiro = evolucao.get(0);
      assertThat(janeiro.receitas()).isEqualByComparingTo("300.00");
      assertThat(janeiro.despesas()).isEqualByComparingTo("100.00");
      assertThat(janeiro.saldo()).isEqualByComparingTo("200.00");
      EvolucaoMensalResponseDTO fevereiro = evolucao.get(1);
      assertThat(fevereiro.receitas()).isEqualByComparingTo(BigDecimal.ZERO);
      assertThat(fevereiro.despesas()).isEqualByComparingTo(BigDecimal.ZERO);
      assertThat(fevereiro.saldo()).isEqualByComparingTo(BigDecimal.ZERO);
      EvolucaoMensalResponseDTO marco = evolucao.get(2);
      assertThat(marco.receitas()).isEqualByComparingTo("50.00");
      assertThat(marco.despesas()).isEqualByComparingTo(BigDecimal.ZERO);
      assertThat(marco.saldo()).isEqualByComparingTo("50.00");
   }

   @Test
   void evolucaoAnual_despesaMaiorQueReceita_deveRetornarSaldoNegativo() {
      when(gastoService.totalPorMesNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of(new GastoTotalPorMesDTO(6, new BigDecimal("500.00"))));
      when(rendaService.somaRendaDoMes(any(LocalDate.class), eq(idUser)))
         .thenReturn(new BigDecimal("200.00"));

      EvolucaoMensalResponseDTO junho = service.evolucaoAnual(2024, userData).get(5);

      assertThat(junho.mes()).isEqualTo(6);
      assertThat(junho.saldo()).isEqualByComparingTo("-300.00");
   }

   @Test
   void evolucaoAnual_deveConsultarDeJaneiroAteJaneiroDoAnoSeguinte() {
      when(gastoService.totalPorMesNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of());
      when(rendaService.somaRendaDoMes(any(LocalDate.class), eq(idUser)))
         .thenReturn(BigDecimal.ZERO);

      service.evolucaoAnual(2024, userData);

      verify(gastoService).totalPorMesNoPeriodo(LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1), idUser);
      verify(rendaService).somaRendaDoMes(LocalDate.of(2024, 1, 1), idUser);
      verify(rendaService).somaRendaDoMes(LocalDate.of(2024, 12, 1), idUser);
   }

   @Test
   void evolucaoAnual_anoFuturo_naoDeveContarRendaQueAindaNaoEntrou() {
      int anoQueVem = YearMonth.now().getYear() + 1;
      when(gastoService.totalPorMesNoPeriodo(any(LocalDate.class), any(LocalDate.class), eq(idUser)))
         .thenReturn(List.of());

      List<EvolucaoMensalResponseDTO> evolucao = service.evolucaoAnual(anoQueVem, userData);

      assertThat(evolucao).allSatisfy(mes -> assertThat(mes.receitas()).isEqualByComparingTo(BigDecimal.ZERO));
      verifyNoInteractions(rendaService);
   }

   @ParameterizedTest
   @ValueSource(ints = {-2026, 1999, 2101})
   void evolucaoAnual_anoInvalido_deveLancarValorInvalido(int anoInvalido) {
      assertThatThrownBy(() -> service.evolucaoAnual(anoInvalido, userData))
         .isInstanceOf(ValorInvalidoException.class);

      verifyNoInteractions(gastoService, rendaService);
   }

   @Test
   void resumoReceitasMesResponseDTO_naoDeveMexerNosGastos() {
      when(rendaService.somaRendaDoMes(any(LocalDate.class), eq(idUser)))
         .thenReturn(BigDecimal.ZERO);

      service.resumoReceitasMesResponseDTO(userData);

      verifyNoInteractions(gastoService);
   }
}
