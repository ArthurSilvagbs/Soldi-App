package com.github.ArthurSilvagbs.SoldiAPI.gasto;

import com.github.ArthurSilvagbs.SoldiAPI.categoria.CategoriaService;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoTotalPorCategoriaDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoTotalPorMesDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoUpdateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.paginacao.PaginacaoDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import com.github.ArthurSilvagbs.SoldiAPI.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GastoServiceTest {

   @Mock
   private GastoRepository repository;

   @Mock
   private CategoriaService categoriaService;

   @Mock
   private UserService userService;

   @Spy
   private GastoMapper mapper = new GastoMapper();

   @InjectMocks
   private GastoService service;

   private final UUID idUser = UUID.randomUUID();
   private final JWTUserData userData = new JWTUserData(idUser, "arthur@email.com", "USER");
   private final Pageable pg = PageRequest.of(0, 20, Sort.by("data").descending());

   private GastoCreateDTO criarDto(UUID idCategoria, BigDecimal valor) {
      return new GastoCreateDTO(idCategoria, "Mercado", valor, LocalDate.of(2026, 1, 10));
   }

   // ---------- registrarGasto ----------

   @Test
   void registrarGasto_deveSalvarERetornarResponse() {
      UUID idCategoria = UUID.randomUUID();
      GastoCreateDTO dto = criarDto(idCategoria, new BigDecimal("150.00"));

      when(userService.verificarSeIdUserJaCadastrado(idUser)).thenReturn(true);
      when(categoriaService.verificarSeCategoriaExiste(idCategoria, userData)).thenReturn(true);
      when(repository.saveAndFlush(any(Gasto.class))).thenAnswer(inv -> inv.getArgument(0));

      GastoResponseDTO response = service.registrarGasto(dto, userData);

      assertThat(response.idUser()).isEqualTo(idUser);
      assertThat(response.idCategoria()).isEqualTo(idCategoria);
      assertThat(response.valor()).isEqualTo(new BigDecimal("150.00"));
      verify(repository).saveAndFlush(any(Gasto.class));
   }

   @Test
   void registrarGasto_usuarioInexistente_deveLancarNaoEncontrada() {
      GastoCreateDTO dto = criarDto(UUID.randomUUID(), new BigDecimal("150.00"));
      when(userService.verificarSeIdUserJaCadastrado(idUser)).thenReturn(false);

      assertThatThrownBy(() -> service.registrarGasto(dto, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   @Test
   void registrarGasto_categoriaInexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      UUID idCategoria = UUID.randomUUID();
      GastoCreateDTO dto = criarDto(idCategoria, new BigDecimal("150.00"));
      when(userService.verificarSeIdUserJaCadastrado(idUser)).thenReturn(true);
      when(categoriaService.verificarSeCategoriaExiste(idCategoria, userData)).thenReturn(false);

      assertThatThrownBy(() -> service.registrarGasto(dto, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   @Test
   void registrarGasto_valorMenorOuIgualAZero_deveLancarValorInvalido() {
      UUID idCategoria = UUID.randomUUID();
      GastoCreateDTO dto = criarDto(idCategoria, new BigDecimal("0.00"));
      when(userService.verificarSeIdUserJaCadastrado(idUser)).thenReturn(true);
      when(categoriaService.verificarSeCategoriaExiste(idCategoria, userData)).thenReturn(true);

      assertThatThrownBy(() -> service.registrarGasto(dto, userData))
         .isInstanceOf(ValorInvalidoException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   @Test
   void registrarGasto_categoriaInvalidaEValorInvalido_devePriorizarCategoriaNaoEncontrada() {
      // O código valida a categoria antes do valor, então, com os dois inválidos
      // ao mesmo tempo, quem vence é a exceção de categoria não encontrada.
      UUID idCategoria = UUID.randomUUID();
      GastoCreateDTO dto = criarDto(idCategoria, new BigDecimal("-10.00"));
      when(userService.verificarSeIdUserJaCadastrado(idUser)).thenReturn(true);
      when(categoriaService.verificarSeCategoriaExiste(idCategoria, userData)).thenReturn(false);

      assertThatThrownBy(() -> service.registrarGasto(dto, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   // ---------- buscarGastoPorId ----------

   @Test
   void buscarGastoPorId_deveRetornarGastoDoUsuario() {
      UUID idGasto = UUID.randomUUID();
      Gasto gasto = new Gasto(idUser, UUID.randomUUID(), "Mercado", new BigDecimal("150.00"), LocalDate.of(2026, 1, 10));
      when(repository.findByIdGastoAndIdUser(idGasto, idUser)).thenReturn(Optional.of(gasto));

      GastoResponseDTO response = service.buscarGastoPorId(idGasto, userData);

      assertThat(response.descricao()).isEqualTo("Mercado");
   }

   @Test
   void buscarGastoPorId_inexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      UUID idGasto = UUID.randomUUID();
      when(repository.findByIdGastoAndIdUser(idGasto, idUser)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.buscarGastoPorId(idGasto, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);
   }

   // ---------- buscarGastoPorValor ----------

   @Test
   void buscarGastoPorValor_devePreservarDadosDaPagina() {
      BigDecimal valor = new BigDecimal("150.00");
      Gasto gasto = new Gasto(idUser, UUID.randomUUID(), "Mercado", valor, LocalDate.of(2026, 1, 10));
      when(repository.findByValorAndIdUser(valor, idUser, pg)).thenReturn(new PageImpl<>(List.of(gasto)));

      Page<GastoResponseDTO> response = service.buscarGastoPorValor(valor, new PaginacaoDTO(null, null), userData);

      assertThat(response.getTotalElements()).isEqualTo(1);
      assertThat(response.getContent()).extracting(GastoResponseDTO::valor).containsExactly(valor);
   }

   // ---------- buscarTodosOsGastos ----------

   @Test
   void buscarTodosOsGastos_devePreservarDadosDaPagina() {
      Gasto gastoA = new Gasto(idUser, UUID.randomUUID(), "Mercado", new BigDecimal("150.00"), LocalDate.of(2026, 1, 10));
      Gasto gastoB = new Gasto(idUser, UUID.randomUUID(), "Lazer", new BigDecimal("80.00"), LocalDate.of(2026, 1, 5));
      when(repository.findByIdUser(idUser, pg)).thenReturn(new PageImpl<>(List.of(gastoA, gastoB)));

      Page<GastoResponseDTO> response = service.buscarTodosOsGastos(new PaginacaoDTO(null, null), userData);

      assertThat(response.getContent()).extracting(GastoResponseDTO::descricao)
         .containsExactly("Mercado", "Lazer");
   }

   @Test
   void buscarTodosOsGastos_comPaginaETamanho_deveConverterPaginaParaIndiceZero() {
      Pageable pgPedido = PageRequest.of(2, 5, Sort.by("data").descending());
      Gasto gasto = new Gasto(idUser, UUID.randomUUID(), "Lazer", new BigDecimal("80.00"), LocalDate.of(2026, 1, 5));
      when(repository.findByIdUser(idUser, pgPedido)).thenReturn(new PageImpl<>(List.of(gasto)));

      Page<GastoResponseDTO> response = service.buscarTodosOsGastos(new PaginacaoDTO(3, 5), userData);

      assertThat(response.getContent()).extracting(GastoResponseDTO::descricao).containsExactly("Lazer");
      verify(repository).findByIdUser(idUser, pgPedido);
   }

   // ---------- totalPorCategoriaNoPeriodo ----------

   @Test
   void totalPorCategoriaNoPeriodo_deveRepassarListaDoRepositoryParaOPeriodoEUsuario() {
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      List<GastoTotalPorCategoriaDTO> esperado = List.of(
         new GastoTotalPorCategoriaDTO(UUID.randomUUID(), "Lazer", new BigDecimal("200.00")),
         new GastoTotalPorCategoriaDTO(UUID.randomUUID(), "Mercado", new BigDecimal("150.50")));
      when(repository.totalPorCategoriaNoPeriodo(inicio, fim, idUser)).thenReturn(esperado);

      List<GastoTotalPorCategoriaDTO> totais = service.totalPorCategoriaNoPeriodo(inicio, fim, idUser);

      assertThat(totais).isEqualTo(esperado);
      verify(repository).totalPorCategoriaNoPeriodo(inicio, fim, idUser);
   }

   @Test
   void totalPorCategoriaNoPeriodo_semGastos_deveRetornarListaVazia() {
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      when(repository.totalPorCategoriaNoPeriodo(inicio, fim, idUser)).thenReturn(List.of());

      assertThat(service.totalPorCategoriaNoPeriodo(inicio, fim, idUser)).isEmpty();
   }

   // ---------- totalPorMesNoPeriodo ----------

   @Test
   void totalPorMesNoPeriodo_deveRepassarListaDoRepositoryParaOPeriodoEUsuario() {
      LocalDate inicio = LocalDate.of(2026, 1, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      List<GastoTotalPorMesDTO> esperado = List.of(
         new GastoTotalPorMesDTO(1, new BigDecimal("150.50")),
         new GastoTotalPorMesDTO(12, new BigDecimal("200.00")));
      when(repository.totalPorMesNoPeriodo(inicio, fim, idUser)).thenReturn(esperado);

      List<GastoTotalPorMesDTO> totais = service.totalPorMesNoPeriodo(inicio, fim, idUser);

      assertThat(totais).isEqualTo(esperado);
      verify(repository).totalPorMesNoPeriodo(inicio, fim, idUser);
   }

   @Test
   void totalPorMesNoPeriodo_semGastos_deveRetornarListaVazia() {
      LocalDate inicio = LocalDate.of(2026, 1, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      when(repository.totalPorMesNoPeriodo(inicio, fim, idUser)).thenReturn(List.of());

      assertThat(service.totalPorMesNoPeriodo(inicio, fim, idUser)).isEmpty();
   }

   // ---------- somaGastoMesAtual ----------

   @Test
   void somaGastoMesAtual_deveRetornarTotalDoRepositoryParaOPeriodoEUsuario() {
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      when(repository.sumGastoDoMesAtualByIdUser(inicio, fim, idUser)).thenReturn(new BigDecimal("230.00"));

      BigDecimal total = service.somaGastoMesAtual(inicio, fim, idUser);

      assertThat(total).isEqualByComparingTo("230.00");
      verify(repository).sumGastoDoMesAtualByIdUser(inicio, fim, idUser);
   }

   @Test
   void somaGastoMesAtual_semGastosNoPeriodo_repassaZeroDoRepository() {
      // A query usa COALESCE, então o repository devolve zero (não null) quando não há linhas.
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      when(repository.sumGastoDoMesAtualByIdUser(inicio, fim, idUser)).thenReturn(BigDecimal.ZERO);

      BigDecimal total = service.somaGastoMesAtual(inicio, fim, idUser);

      assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
   }

   @Test
   void somaGastoMesAtual_deveConsultarSomenteOUsuarioInformado() {
      UUID outroUser = UUID.randomUUID();
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      when(repository.sumGastoDoMesAtualByIdUser(inicio, fim, outroUser)).thenReturn(new BigDecimal("10.00"));

      BigDecimal total = service.somaGastoMesAtual(inicio, fim, outroUser);

      assertThat(total).isEqualByComparingTo("10.00");
      verify(repository, never()).sumGastoDoMesAtualByIdUser(inicio, fim, idUser);
   }

   // ---------- buscarTodosOsGastosPorCategoria ----------

   @Test
   void buscarTodosOsGastosPorCategoria_devePreservarDadosDaPagina() {
      UUID idCategoria = UUID.randomUUID();
      Gasto gasto = new Gasto(idUser, idCategoria, "Mercado", new BigDecimal("150.00"), LocalDate.of(2026, 1, 10));
      when(categoriaService.verificarSeCategoriaExiste(idCategoria, userData)).thenReturn(true);
      when(repository.findByIdCategoriaAndIdUser(idCategoria, idUser, pg)).thenReturn(new PageImpl<>(List.of(gasto)));

      Page<GastoResponseDTO> response = service.buscarTodosOsGastosPorCategoria(idCategoria, new PaginacaoDTO(null, null), userData);

      assertThat(response.getContent()).extracting(GastoResponseDTO::idCategoria).containsExactly(idCategoria);
   }

   @Test
   void buscarTodosOsGastosPorCategoria_categoriaInexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      UUID idCategoria = UUID.randomUUID();
      when(categoriaService.verificarSeCategoriaExiste(idCategoria, userData)).thenReturn(false);

      assertThatThrownBy(() -> service.buscarTodosOsGastosPorCategoria(idCategoria, new PaginacaoDTO(null, null), userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).findByIdCategoriaAndIdUser(any(), any(), any());
   }

   // ---------- editarGasto ----------

   @Test
   void editarGasto_valorMenorOuIgualAZero_deveLancarValorInvalido() {
      UUID idGasto = UUID.randomUUID();
      Gasto gasto = new Gasto(idUser, UUID.randomUUID(), "Mercado", new BigDecimal("150.00"), LocalDate.of(2026, 1, 10));
      GastoUpdateDTO dto = new GastoUpdateDTO(gasto.getIdCategoria(), "Mercado", new BigDecimal("0.00"), LocalDate.of(2026, 1, 10));
      when(repository.findByIdGastoAndIdUser(idGasto, idUser)).thenReturn(Optional.of(gasto));

      assertThatThrownBy(() -> service.editarGasto(idGasto, dto, userData))
         .isInstanceOf(ValorInvalidoException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   @Test
   void editarGasto_inexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      UUID idGasto = UUID.randomUUID();
      GastoUpdateDTO dto = new GastoUpdateDTO(UUID.randomUUID(), "Mercado", new BigDecimal("150.00"), LocalDate.of(2026, 1, 10));
      when(repository.findByIdGastoAndIdUser(idGasto, idUser)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.editarGasto(idGasto, dto, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   /**
    * Regra de negócio esperada: trocar para uma categoria válida e minha deve funcionar.
    * BUG CONHECIDO: GastoService.editarGasto valida gasto.getIdCategoria() (a categoria
    * ATUAL do gasto) em vez de dto.idCategoria() (a nova categoria pedida). Este teste
    * documenta o comportamento correto e é esperado que falhe por causa desse bug
    * (não corrigir GastoService para fazê-lo passar).
    */
   @Test
   void editarGasto_novaCategoriaValidaDoUsuario_deveAtualizarGasto() {
      UUID idGasto = UUID.randomUUID();
      UUID categoriaAntiga = UUID.randomUUID();
      UUID categoriaNova = UUID.randomUUID();
      Gasto gasto = new Gasto(idUser, categoriaAntiga, "Mercado", new BigDecimal("50.00"), LocalDate.of(2026, 1, 1));
      GastoUpdateDTO dto = new GastoUpdateDTO(categoriaNova, "Farmácia", new BigDecimal("75.00"), LocalDate.of(2026, 1, 5));

      when(repository.findByIdGastoAndIdUser(idGasto, idUser)).thenReturn(Optional.of(gasto));
      when(categoriaService.verificarSeCategoriaExiste(categoriaNova, userData)).thenReturn(true);
      when(repository.saveAndFlush(gasto)).thenReturn(gasto);

      GastoResponseDTO response = service.editarGasto(idGasto, dto, userData);

      assertThat(response.idCategoria()).isEqualTo(categoriaNova);
      assertThat(response.descricao()).isEqualTo("Farmácia");
      assertThat(response.valor()).isEqualTo(new BigDecimal("75.00"));
   }

   /**
    * Regra de negócio esperada: trocar para uma categoria inexistente ou de outro
    * usuário deve ser rejeitada. BUG CONHECIDO: ver comentário do teste acima — este
    * teste também é esperado que falhe, pois o código atual não impede a troca.
    */
   @Test
   void editarGasto_novaCategoriaInexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      UUID idGasto = UUID.randomUUID();
      UUID categoriaAntiga = UUID.randomUUID();
      UUID categoriaInvalida = UUID.randomUUID();
      Gasto gasto = new Gasto(idUser, categoriaAntiga, "Mercado", new BigDecimal("50.00"), LocalDate.of(2026, 1, 1));
      GastoUpdateDTO dto = new GastoUpdateDTO(categoriaInvalida, "Farmácia", new BigDecimal("75.00"), LocalDate.of(2026, 1, 5));

      when(repository.findByIdGastoAndIdUser(idGasto, idUser)).thenReturn(Optional.of(gasto));
      when(categoriaService.verificarSeCategoriaExiste(categoriaInvalida, userData)).thenReturn(false);

      assertThatThrownBy(() -> service.editarGasto(idGasto, dto, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   // ---------- excluirGasto ----------

   @Test
   void excluirGasto_deveRemover() {
      UUID idGasto = UUID.randomUUID();
      Gasto gasto = new Gasto(idUser, UUID.randomUUID(), "Mercado", new BigDecimal("150.00"), LocalDate.of(2026, 1, 10));
      when(repository.findByIdGastoAndIdUser(idGasto, idUser)).thenReturn(Optional.of(gasto));

      service.excluirGasto(idGasto, userData);

      verify(repository).delete(gasto);
   }

   @Test
   void excluirGasto_inexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      UUID idGasto = UUID.randomUUID();
      when(repository.findByIdGastoAndIdUser(idGasto, idUser)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.excluirGasto(idGasto, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).delete(any());
   }
}
