package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.paginacao.PaginacaoDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaResponseDTO;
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
      return new Renda(idUser, nome, "Descricao", new BigDecimal(valor), LocalDate.of(2026, 1, 1), null);
   }

   private RendaCreateDTO criarDto(String valor) {
      return new RendaCreateDTO("Salario", "Salario liquido", new BigDecimal(valor), LocalDate.of(2026, 1, 15), null);
   }

   private RendaUpdateDTO atualizarDto(String valor) {
      return new RendaUpdateDTO("Freela", "Projeto extra", new BigDecimal(valor), LocalDate.of(2026, 2, 20), null, null);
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

   // ---------- somaRendaDoMes ----------

   @Test
   void somaRendaDoMes_deveSomarOLiquidoDasRendasAtivas() {
      LocalDate mes = LocalDate.of(2026, 12, 1);
      when(repository.findAtivasNoMes(mes, idUser)).thenReturn(List.of(
            new Renda(idUser, "A", "A", new BigDecimal("4000.00"), mes, mes),
            new Renda(idUser, "B", "B", new BigDecimal("200.50"), mes, null)));

      assertThat(service.somaRendaDoMes(mes, idUser)).isEqualByComparingTo("4200.50");
      verify(repository).findAtivasNoMes(mes, idUser);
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
   void editarRenda_comVigencia_deveEncerrarAAntigaECriarUmaNova() {
      UUID idRenda = UUID.randomUUID();
      Renda antiga = novaRenda("Salario", "3000.00");
      when(repository.findByIdRendaAndIdUser(idRenda, idUser)).thenReturn(Optional.of(antiga));
      when(repository.saveAndFlush(any(Renda.class))).thenAnswer(inv -> inv.getArgument(0));
      RendaUpdateDTO dto = new RendaUpdateDTO("Salario", "Com aumento", new BigDecimal("3500.00"),
         LocalDate.of(2026, 1, 1), null, LocalDate.of(2026, 6, 15));

      RendaResponseDTO response = service.editarRenda(dto, idRenda, userData);

      assertThat(antiga.getMesFim()).isEqualTo(LocalDate.of(2026, 5, 1));
      assertThat(antiga.getValorLiquido()).isEqualByComparingTo("3000.00");
      assertThat(response.mesReferencia()).isEqualTo(LocalDate.of(2026, 6, 1));
      assertThat(response.mesFim()).isNull();
      assertThat(response.valorLiquido()).isEqualByComparingTo("3500.00");
      verify(repository).save(antiga);
   }

   @Test
   void editarRenda_comVigenciaNoMesInicial_deveEditarARendaNoLugar() {
      UUID idRenda = UUID.randomUUID();
      Renda renda = novaRenda("Salario", "3000.00");
      when(repository.findByIdRendaAndIdUser(idRenda, idUser)).thenReturn(Optional.of(renda));
      RendaUpdateDTO dto = new RendaUpdateDTO("Salario", "Corrigido", new BigDecimal("3100.00"),
         LocalDate.of(2026, 1, 1), null, LocalDate.of(2026, 1, 1));

      service.editarRenda(dto, idRenda, userData);

      assertThat(renda.getMesFim()).isNull();
      assertThat(renda.getValorLiquido()).isEqualByComparingTo("3100.00");
      verify(repository, never()).save(any());
   }

   @Test
   void editarRenda_comVigenciaDepoisDoFim_deveLancarExcecaoSemSalvar() {
      UUID idRenda = UUID.randomUUID();
      Renda renda = new Renda(idUser, "Freela", "Descricao", new BigDecimal("900.00"),
         LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 1));
      when(repository.findByIdRendaAndIdUser(idRenda, idUser)).thenReturn(Optional.of(renda));
      RendaUpdateDTO dto = new RendaUpdateDTO("Freela", "Descricao", new BigDecimal("1000.00"),
         LocalDate.of(2026, 1, 1), null, LocalDate.of(2026, 6, 1));

      assertThatThrownBy(() -> service.editarRenda(dto, idRenda, userData))
         .isInstanceOf(ValorInvalidoException.class);

      assertThat(renda.getMesFim()).isEqualTo(LocalDate.of(2026, 3, 1));
      verify(repository, never()).save(any());
      verify(repository, never()).saveAndFlush(any());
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
