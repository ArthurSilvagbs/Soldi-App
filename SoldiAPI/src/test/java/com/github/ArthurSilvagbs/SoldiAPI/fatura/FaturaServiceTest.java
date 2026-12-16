package com.github.ArthurSilvagbs.SoldiAPI.fatura;

import com.github.ArthurSilvagbs.SoldiAPI.cartao.CartaoService;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.categoria.CategoriaService;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.FaturaJaPagaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.LimiteInsuficienteException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.CompraCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.FaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.ItemFaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.GastoService;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FaturaServiceTest {

   @Mock
   private FaturaRepository repository;

   @Mock
   private ItemFaturaRepository itemRepository;

   @Mock
   private CartaoService cartaoService;

   @Mock
   private CategoriaService categoriaService;

   @Mock
   private GastoService gastoService;

   @Spy
   private FaturaMapper mapper = new FaturaMapper();

   @InjectMocks
   private FaturaService service;

   private final UUID idUser = UUID.randomUUID();
   private final UUID idCartao = UUID.randomUUID();
   private final UUID idCategoria = UUID.randomUUID();
   private final UUID idFatura = UUID.randomUUID();
   private final JWTUserData userData = new JWTUserData(idUser, "arthur@email.com", "USER");

   private CompraCreateDTO compra(String valor, int parcelas, LocalDate data) {
      return new CompraCreateDTO(idCartao, idCategoria, "Notebook", new BigDecimal(valor), parcelas, data);
   }

   private void prepararCompra(int diaFechamento, int diaVencimento, String emAberto) {
      when(cartaoService.buscarCartaoPorId(idCartao, userData)).thenReturn(new CartaoResponseDTO(
         idCartao, idUser, "Nubank", new BigDecimal("1000.00"), diaFechamento, diaVencimento, "#534AB7", null));
      when(categoriaService.verificarSeCategoriaExiste(idCategoria, userData)).thenReturn(true);
      when(itemRepository.sumValorEmAbertoByIdCartao(idCartao)).thenReturn(new BigDecimal(emAberto));
   }

   private void prepararPersistencia() {
      when(repository.findByIdCartaoNoPeriodo(eq(idCartao), any(), any())).thenReturn(Optional.empty());
      when(repository.save(any(Fatura.class))).thenAnswer(inv -> inv.getArgument(0));
      when(itemRepository.saveAllAndFlush(anyList())).thenAnswer(inv -> inv.getArgument(0));
   }

   private List<LocalDate> vencimentosCriados(int quantidade) {
      ArgumentCaptor<Fatura> captor = ArgumentCaptor.forClass(Fatura.class);
      verify(repository, times(quantidade)).save(captor.capture());
      return captor.getAllValues().stream().map(Fatura::getDataVencimento).toList();
   }

   @Test
   void registrarCompra_em3x_deveCriarUmItemEmCadaFaturaSeguinte() {
      prepararCompra(3, 10, "0.00");
      prepararPersistencia();

      List<ItemFaturaResponseDTO> itens = service.registrarCompra(
         compra("900.00", 3, LocalDate.of(2027, 1, 15)), userData);

      assertThat(vencimentosCriados(3)).containsExactly(
         LocalDate.of(2027, 2, 10), LocalDate.of(2027, 3, 10), LocalDate.of(2027, 4, 10));
      assertThat(itens).extracting(ItemFaturaResponseDTO::numeroParcela).containsExactly(1, 2, 3);
      assertThat(itens).extracting(ItemFaturaResponseDTO::valor).containsOnly(new BigDecimal("300.00"));
      assertThat(itens).extracting(ItemFaturaResponseDTO::idCompra).containsOnly(itens.getFirst().idCompra());
      verify(gastoService, never()).registrarGasto(any(), any());
   }

   @Test
   void registrarCompra_comDivisaoInexata_deveDeixarOsCentavosNaPrimeiraParcela() {
      prepararCompra(3, 10, "0.00");
      prepararPersistencia();

      List<ItemFaturaResponseDTO> itens = service.registrarCompra(
         compra("100.00", 3, LocalDate.of(2027, 1, 15)), userData);

      assertThat(itens).extracting(ItemFaturaResponseDTO::valor).containsExactly(
         new BigDecimal("33.34"), new BigDecimal("33.33"), new BigDecimal("33.33"));
   }

   @ParameterizedTest(name = "fecha dia {0}, vence dia {1}, compra em {2}: vence em {3}")
   @CsvSource({
      "3, 10, 2027-03-03, 2027-03-10",
      "3, 10, 2027-03-04, 2027-04-10",
      "25, 5, 2027-03-25, 2027-04-05",
      "25, 5, 2027-03-26, 2027-05-05",
      "20, 31, 2027-02-10, 2027-02-28",
      "31, 10, 2027-02-28, 2027-03-10",
      "3, 10, 2026-12-15, 2027-01-10"
   })
   void registrarCompra_deveCairNaFaturaCertaConformeOFechamento(
      int diaFechamento, int diaVencimento, LocalDate dataCompra, LocalDate vencimentoEsperado
   ) {
      prepararCompra(diaFechamento, diaVencimento, "0.00");
      prepararPersistencia();

      service.registrarCompra(compra("100.00", 1, dataCompra), userData);

      assertThat(vencimentosCriados(1)).containsExactly(vencimentoEsperado);
   }

   @Test
   void registrarCompra_vencimentoDia31_naoDeveEncurtarOsMesesSeguintes() {
      prepararCompra(20, 31, "0.00");
      prepararPersistencia();

      service.registrarCompra(compra("300.00", 3, LocalDate.of(2027, 1, 10)), userData);

      assertThat(vencimentosCriados(3)).containsExactly(
         LocalDate.of(2027, 1, 31), LocalDate.of(2027, 2, 28), LocalDate.of(2027, 3, 31));
   }

   @Test
   void registrarCompra_comFaturaExistente_deveReaproveitar() {
      prepararCompra(3, 10, "0.00");
      Fatura existente = new Fatura(idUser, idCartao, LocalDate.of(2027, 2, 10));
      when(repository.findByIdCartaoNoPeriodo(idCartao, LocalDate.of(2027, 2, 1), LocalDate.of(2027, 3, 1)))
         .thenReturn(Optional.of(existente));
      when(itemRepository.saveAllAndFlush(anyList())).thenAnswer(inv -> inv.getArgument(0));

      service.registrarCompra(compra("100.00", 1, LocalDate.of(2027, 1, 15)), userData);

      verify(repository, never()).save(any());
   }

   @Test
   void registrarCompra_queUsaExatamenteOLimite_devePassar() {
      prepararCompra(3, 10, "900.00");
      prepararPersistencia();

      assertThat(service.registrarCompra(compra("100.00", 1, LocalDate.of(2027, 1, 15)), userData)).hasSize(1);
   }

   @ParameterizedTest
   @CsvSource({"0.00, 1000.01, 1", "0.00, 1200.00, 3", "900.00, 100.01, 1"})
   void registrarCompra_acimaDoLimite_deveLancarExcecaoENaoSalvar(String emAberto, String valor, int parcelas) {
      prepararCompra(3, 10, emAberto);

      assertThatThrownBy(() -> service.registrarCompra(
         compra(valor, parcelas, LocalDate.of(2027, 1, 15)), userData))
         .isInstanceOf(LimiteInsuficienteException.class);

      verify(repository, never()).save(any());
      verify(itemRepository, never()).saveAllAndFlush(anyList());
   }

   @Test
   void registrarCompra_comParcelaMenorQueUmCentavo_deveLancarExcecao() {
      prepararCompra(3, 10, "0.00");

      assertThatThrownBy(() -> service.registrarCompra(
         compra("0.02", 3, LocalDate.of(2027, 1, 15)), userData))
         .isInstanceOf(ValorInvalidoException.class);
   }

   @Test
   void registrarCompra_comCategoriaInexistente_deveLancarExcecao() {
      when(categoriaService.verificarSeCategoriaExiste(idCategoria, userData)).thenReturn(false);

      assertThatThrownBy(() -> service.registrarCompra(
         compra("100.00", 1, LocalDate.of(2027, 1, 15)), userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);
   }

   @Test
   void registrarCompra_emFaturaPaga_deveLancarExcecao() {
      prepararCompra(3, 10, "0.00");
      Fatura paga = new Fatura(idUser, idCartao, LocalDate.of(2027, 2, 10));
      paga.pagar(LocalDate.of(2027, 2, 5));
      when(repository.findByIdCartaoNoPeriodo(eq(idCartao), any(), any())).thenReturn(Optional.of(paga));

      assertThatThrownBy(() -> service.registrarCompra(
         compra("100.00", 1, LocalDate.of(2027, 1, 15)), userData))
         .isInstanceOf(FaturaJaPagaException.class);
   }

   @Test
   void pagarFatura_deveGerarUmGastoPorItemEMarcarComoPaga() {
      Fatura fatura = new Fatura(idUser, idCartao, LocalDate.of(2027, 2, 10));
      LocalDate dataCompra = LocalDate.of(2027, 1, 15);
      when(repository.findByIdFaturaAndIdUserComTrava(idFatura, idUser)).thenReturn(Optional.of(fatura));
      when(repository.saveAndFlush(fatura)).thenReturn(fatura);
      when(itemRepository.findByIdsFatura(List.of(idFatura))).thenReturn(List.of(
         new ItemFatura(idUser, idFatura, UUID.randomUUID(), idCategoria, "Notebook", new BigDecimal("300.00"), dataCompra, 1, 3, false),
         new ItemFatura(idUser, idFatura, UUID.randomUUID(), idCategoria, "Mercado", new BigDecimal("50.00"), dataCompra, 1, 1, false)));

      FaturaResponseDTO response = service.pagarFatura(idFatura, userData);

      assertThat(response.paga()).isTrue();
      assertThat(response.dataPagamento()).isNotNull();
      assertThat(response.total()).isEqualByComparingTo("350.00");
      verify(gastoService).registrarGasto(new GastoCreateDTO(
         idCategoria, "Notebook (1/3)", new BigDecimal("300.00"), response.dataPagamento()), userData);
      verify(gastoService).registrarGasto(new GastoCreateDTO(
         idCategoria, "Mercado", new BigDecimal("50.00"), response.dataPagamento()), userData);
   }

   @Test
   void pagarFatura_jaPaga_deveLancarExcecaoENaoGerarGasto() {
      Fatura paga = new Fatura(idUser, idCartao, LocalDate.of(2027, 2, 10));
      paga.pagar(LocalDate.of(2027, 2, 10));
      when(repository.findByIdFaturaAndIdUserComTrava(idFatura, idUser)).thenReturn(Optional.of(paga));

      assertThatThrownBy(() -> service.pagarFatura(idFatura, userData)).isInstanceOf(FaturaJaPagaException.class);

      verify(gastoService, never()).registrarGasto(any(), any());
   }

   @Test
   void fatura_deOutroUsuario_deveLancarExcecao() {
      when(repository.findByIdFaturaAndIdUser(idFatura, idUser)).thenReturn(Optional.empty());
      when(repository.findByIdFaturaAndIdUserComTrava(idFatura, idUser)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.buscarFaturaPorId(idFatura, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);
      assertThatThrownBy(() -> service.pagarFatura(idFatura, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);
   }
}
