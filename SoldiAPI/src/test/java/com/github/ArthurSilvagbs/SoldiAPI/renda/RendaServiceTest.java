package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.paginacao.PaginacaoDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaTotalPorMesDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaUpdateDTO;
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
class RendaServiceTest {

   @Mock
   private RendaRepository repository;

   @Mock
   private UserService userService;

   @Spy
   private RendaMapper mapper = new RendaMapper();

   @InjectMocks
   private RendaService service;

   private final UUID idUser = UUID.randomUUID();
   private final JWTUserData userData = new JWTUserData(idUser, "arthur@email.com", "USER");

   private Renda novaRenda(String nome, String valor) {
      return new Renda(idUser, nome, "Descricao", new BigDecimal(valor), LocalDate.of(2026, 1, 1));
   }

   private RendaCreateDTO criarDto(String valor) {
      return new RendaCreateDTO("Salario", "Salario liquido", new BigDecimal(valor), LocalDate.of(2026, 1, 15));
   }

   private RendaUpdateDTO atualizarDto(String valor) {
      return new RendaUpdateDTO("Freela", "Projeto extra", new BigDecimal(valor), LocalDate.of(2026, 2, 20));
   }

   // ---------- registrarRenda ----------

   @Test
   void registrarRenda_deveSalvarComMesNoDiaUm() {
      when(repository.saveAndFlush(any(Renda.class))).thenAnswer(inv -> inv.getArgument(0));

      RendaResponseDTO response = service.registrarRenda(criarDto("3500.00"), userData);

      assertThat(response.idUser()).isEqualTo(idUser);
      assertThat(response.nome()).isEqualTo("Salario");
      assertThat(response.valorLiquido()).isEqualTo(new BigDecimal("3500.00"));
      assertThat(response.mesReferencia()).isEqualTo(LocalDate.of(2026, 1, 1));
      verify(repository).saveAndFlush(any(Renda.class));
   }

   @Test
   void registrarRenda_valorZero_deveLancarExcecaoSemSalvar() {
      assertThatThrownBy(() -> service.registrarRenda(criarDto("0.00"), userData))
         .isInstanceOf(IllegalArgumentException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   // ---------- buscarRendaPorId ----------

   @Test
   void buscarRendaPorId_deveRetornarRendaDoUsuario() {
      UUID idRenda = UUID.randomUUID();
      when(repository.findByIdRendaAndIdUser(idRenda, idUser))
         .thenReturn(Optional.of(novaRenda("Salario", "3500.00")));

      assertThat(service.buscarRendaPorId(idRenda, userData).nome()).isEqualTo("Salario");
   }

   @Test
   void buscarRendaPorId_inexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      UUID idRenda = UUID.randomUUID();
      when(repository.findByIdRendaAndIdUser(idRenda, idUser)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.buscarRendaPorId(idRenda, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);
   }

   // ---------- listarRendas ----------

   @Test
   void listarRendas_semParametros_devePedirPrimeiraPaginaComTamanhoPadrao() {
      Pageable pg = PageRequest.of(0, 20, Sort.by("valorLiquido").descending());
      when(repository.findByIdUser(idUser, pg)).thenReturn(
         new PageImpl<>(List.of(novaRenda("Salario", "3500.00"), novaRenda("Freela", "800.00"))));

      Page<RendaResponseDTO> response = service.listarRendas(new PaginacaoDTO(null, null), userData);

      assertThat(response.getContent()).extracting(RendaResponseDTO::nome)
         .containsExactly("Salario", "Freela");
   }

   @Test
   void listarRendas_comPaginaETamanho_deveConverterPaginaParaIndiceZero() {
      Pageable pg = PageRequest.of(1, 10, Sort.by("valorLiquido").descending());
      when(repository.findByIdUser(idUser, pg)).thenReturn(new PageImpl<>(List.of(novaRenda("Freela", "800.00"))));

      Page<RendaResponseDTO> response = service.listarRendas(new PaginacaoDTO(2, 10), userData);

      assertThat(response.getContent()).extracting(RendaResponseDTO::nome).containsExactly("Freela");
      verify(repository).findByIdUser(idUser, pg);
   }

   // ---------- somaRendaMesAtual ----------

   @Test
   void somaRendaMesAtual_deveRetornarTotalDoRepositoryParaOPeriodoEUsuario() {
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      when(repository.sumRendaMesAtualByIdUser(inicio, fim, idUser)).thenReturn(new BigDecimal("4200.00"));

      BigDecimal total = service.somaRendaMesAtual(inicio, fim, idUser);

      assertThat(total).isEqualByComparingTo("4200.00");
      verify(repository).sumRendaMesAtualByIdUser(inicio, fim, idUser);
   }

   @Test
   void somaRendaMesAtual_semRendaNoPeriodo_repassaZeroDoRepository() {
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      when(repository.sumRendaMesAtualByIdUser(inicio, fim, idUser)).thenReturn(BigDecimal.ZERO);

      assertThat(service.somaRendaMesAtual(inicio, fim, idUser)).isEqualByComparingTo(BigDecimal.ZERO);
   }

   @Test
   void somaRendaMesAtual_deveConsultarSomenteOUsuarioInformado() {
      UUID outroUsuario = UUID.randomUUID();
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      when(repository.sumRendaMesAtualByIdUser(inicio, fim, outroUsuario)).thenReturn(new BigDecimal("10.00"));

      service.somaRendaMesAtual(inicio, fim, outroUsuario);

      verify(repository).sumRendaMesAtualByIdUser(inicio, fim, outroUsuario);
      verify(repository, never()).sumRendaMesAtualByIdUser(inicio, fim, idUser);
   }

   // ---------- totalPorMesNoPeriodo ----------

   @Test
   void totalPorMesNoPeriodo_deveRepassarListaDoRepositoryParaOPeriodoEUsuario() {
      LocalDate inicio = LocalDate.of(2026, 1, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      List<RendaTotalPorMesDTO> esperado = List.of(
         new RendaTotalPorMesDTO(1, new BigDecimal("3500.25")),
         new RendaTotalPorMesDTO(12, new BigDecimal("4000.00")));
      when(repository.totalPorMesNoPeriodo(inicio, fim, idUser)).thenReturn(esperado);

      List<RendaTotalPorMesDTO> totais = service.totalPorMesNoPeriodo(inicio, fim, idUser);

      assertThat(totais).isEqualTo(esperado);
      verify(repository).totalPorMesNoPeriodo(inicio, fim, idUser);
   }

   @Test
   void totalPorMesNoPeriodo_semRendas_deveRetornarListaVazia() {
      LocalDate inicio = LocalDate.of(2026, 1, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      when(repository.totalPorMesNoPeriodo(inicio, fim, idUser)).thenReturn(List.of());

      assertThat(service.totalPorMesNoPeriodo(inicio, fim, idUser)).isEmpty();
   }

   // ---------- editarRenda ----------

   @Test
   void editarRenda_deveAtualizarCamposComMesNoDiaUm() {
      UUID idRenda = UUID.randomUUID();
      Renda renda = novaRenda("Salario", "3500.00");
      when(repository.findByIdRendaAndIdUser(idRenda, idUser)).thenReturn(Optional.of(renda));

      RendaResponseDTO response = service.editarRenda(atualizarDto("900.00"), idRenda, userData);

      assertThat(response.nome()).isEqualTo("Freela");
      assertThat(response.descricao()).isEqualTo("Projeto extra");
      assertThat(response.valorLiquido()).isEqualTo(new BigDecimal("900.00"));
      assertThat(response.mesReferencia()).isEqualTo(LocalDate.of(2026, 2, 1));
      verify(repository).saveAndFlush(renda);
   }

   @Test
   void editarRenda_valorNegativo_deveLancarExcecaoSemSalvar() {
      UUID idRenda = UUID.randomUUID();
      when(repository.findByIdRendaAndIdUser(idRenda, idUser))
         .thenReturn(Optional.of(novaRenda("Salario", "3500.00")));

      assertThatThrownBy(() -> service.editarRenda(atualizarDto("-1.00"), idRenda, userData))
         .isInstanceOf(IllegalArgumentException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   @Test
   void editarRenda_inexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      UUID idRenda = UUID.randomUUID();
      when(repository.findByIdRendaAndIdUser(idRenda, idUser)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.editarRenda(atualizarDto("900.00"), idRenda, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   // ---------- excluirRendaPorId ----------

   @Test
   void excluirRendaPorId_deveRemover() {
      UUID idRenda = UUID.randomUUID();
      Renda renda = novaRenda("Salario", "3500.00");
      when(repository.findByIdRendaAndIdUser(idRenda, idUser)).thenReturn(Optional.of(renda));

      service.excluirRendaPorId(idRenda, userData);

      verify(repository).delete(renda);
   }

   @Test
   void excluirRendaPorId_inexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      UUID idRenda = UUID.randomUUID();
      when(repository.findByIdRendaAndIdUser(idRenda, idUser)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.excluirRendaPorId(idRenda, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).delete(any());
   }
}
