package com.github.ArthurSilvagbs.SoldiAPI.cartao;

import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoUpdateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import com.github.ArthurSilvagbs.SoldiAPI.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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
class CartaoServiceTest {

   @Mock
   private CartaoRepository repository;

   @Mock
   private UserService userService;

   @Spy
   private CartaoMapper mapper = new CartaoMapper();

   @InjectMocks
   private CartaoService service;

   private final UUID idUser = UUID.randomUUID();
   private final UUID idCartao = UUID.randomUUID();
   private final JWTUserData userData = new JWTUserData(idUser, "arthur@email.com", "USER");

   private Cartao cartao() {
      return new Cartao(idUser, "Nubank", new BigDecimal("5000.00"), 3, 10, "#534AB7");
   }

   @Test
   void cadastrarCartao_deveSalvarComOUsuarioDoToken() {
      when(userService.verificarSeIdUserJaCadastrado(idUser)).thenReturn(true);
      when(repository.saveAndFlush(any(Cartao.class))).thenAnswer(inv -> inv.getArgument(0));

      CartaoResponseDTO response = service.cadastrarCartao(
         new CartaoCreateDTO("Nubank", new BigDecimal("5000.00"), 3, 10, "#534AB7"), userData);

      assertThat(response.idUser()).isEqualTo(idUser);
      assertThat(response.nome()).isEqualTo("Nubank");
      assertThat(response.limite()).isEqualByComparingTo("5000.00");
      assertThat(response.diaFechamento()).isEqualTo(3);
      assertThat(response.diaVencimento()).isEqualTo(10);
      assertThat(response.cor()).isEqualTo("#534AB7");
   }

   @Test
   void cadastrarCartao_usuarioInexistente_deveLancarNaoEncontrada() {
      when(userService.verificarSeIdUserJaCadastrado(idUser)).thenReturn(false);

      assertThatThrownBy(() -> service.cadastrarCartao(
         new CartaoCreateDTO("Nubank", new BigDecimal("5000.00"), 3, 10, "#534AB7"), userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).saveAndFlush(any());
   }

   @Test
   void buscarCartoesDoUser_semCartoes_deveRetornarListaVazia() {
      when(repository.findByIdUser(idUser)).thenReturn(List.of());

      assertThat(service.buscarCartoesDoUser(userData)).isEmpty();
   }

   @Test
   void editarCartao_deveAlterarTodosOsCampos() {
      Cartao cartao = cartao();
      when(repository.findByIdCartaoAndIdUser(idCartao, idUser)).thenReturn(Optional.of(cartao));
      when(repository.saveAndFlush(cartao)).thenReturn(cartao);

      CartaoResponseDTO response = service.editarCartao(
         idCartao, new CartaoUpdateDTO("Inter", new BigDecimal("800.00"), 20, 28, "#0F6E56"), userData);

      assertThat(response.nome()).isEqualTo("Inter");
      assertThat(response.limite()).isEqualByComparingTo("800.00");
      assertThat(response.diaFechamento()).isEqualTo(20);
      assertThat(response.diaVencimento()).isEqualTo(28);
      assertThat(response.cor()).isEqualTo("#0F6E56");
   }

   @Test
   void excluirCartao_deveRemover() {
      Cartao cartao = cartao();
      when(repository.findByIdCartaoAndIdUser(idCartao, idUser)).thenReturn(Optional.of(cartao));

      service.excluirCartao(idCartao, userData);

      verify(repository).delete(cartao);
   }

   @Test
   void excluirCartao_inexistenteOuDeOutroUsuario_deveLancarNaoEncontrada() {
      when(repository.findByIdCartaoAndIdUser(idCartao, idUser)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.excluirCartao(idCartao, userData))
         .isInstanceOf(EntidadeNaoEncontradaException.class);

      verify(repository, never()).delete(any());
   }
}
