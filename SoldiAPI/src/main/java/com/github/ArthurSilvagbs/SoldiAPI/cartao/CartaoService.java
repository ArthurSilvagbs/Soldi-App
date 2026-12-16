package com.github.ArthurSilvagbs.SoldiAPI.cartao;

import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoUpdateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import com.github.ArthurSilvagbs.SoldiAPI.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartaoService {

   private final CartaoRepository repository;
   private final CartaoMapper mapper;
   private final UserService userService;

   @Transactional
   public CartaoResponseDTO cadastrarCartao(CartaoCreateDTO dto, JWTUserData userData) {
      if (!userService.verificarSeIdUserJaCadastrado(userData.idUsuario())) {
         throw new EntidadeNaoEncontradaException("Usuário não encontrado.");
      }

      Cartao cartao = repository.saveAndFlush(mapper.mapearParaCartao(userData.idUsuario(), dto));

      return mapper.mapearParaResponse(cartao);
   }

   @Transactional(readOnly = true)
   public CartaoResponseDTO buscarCartaoPorId(UUID idCartao, JWTUserData userData) {
      return mapper.mapearParaResponse(buscarCartaoDoUser(idCartao, userData));
   }

   @Transactional(readOnly = true)
   public List<CartaoResponseDTO> buscarCartoesDoUser(JWTUserData userData) {
      return repository.findByIdUser(userData.idUsuario()).stream()
         .map(mapper::mapearParaResponse)
         .toList();
   }

   @Transactional
   public CartaoResponseDTO editarCartao(UUID idCartao, CartaoUpdateDTO dto, JWTUserData userData) {
      Cartao cartao = buscarCartaoDoUser(idCartao, userData);

      cartao.setNome(dto.nome());
      cartao.setLimite(dto.limite());
      cartao.setDiaFechamento(dto.diaFechamento());
      cartao.setDiaVencimento(dto.diaVencimento());
      cartao.setCor(dto.cor());

      return mapper.mapearParaResponse(repository.saveAndFlush(cartao));
   }

   @Transactional
   public void excluirCartao(UUID idCartao, JWTUserData userData) {
      repository.delete(buscarCartaoDoUser(idCartao, userData));
   }

   private Cartao buscarCartaoDoUser(UUID idCartao, JWTUserData userData) {
      return repository.findByIdCartaoAndIdUser(idCartao, userData.idUsuario())
         .orElseThrow(() -> new EntidadeNaoEncontradaException("Cartão não encontrado."));
   }
}
