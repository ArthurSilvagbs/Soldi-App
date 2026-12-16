package com.github.ArthurSilvagbs.SoldiAPI.cartao;

import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoResponseDTO;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CartaoMapper {

   public Cartao mapearParaCartao(UUID idUser, CartaoCreateDTO dto) {
      return new Cartao(
         idUser,
         dto.nome(),
         dto.limite(),
         dto.diaFechamento(),
         dto.diaVencimento(),
         dto.cor()
      );
   }

   public CartaoResponseDTO mapearParaResponse(Cartao cartao) {
      return new CartaoResponseDTO(
         cartao.getIdCartao(),
         cartao.getIdUser(),
         cartao.getNome(),
         cartao.getLimite(),
         cartao.getDiaFechamento(),
         cartao.getDiaVencimento(),
         cartao.getCor(),
         cartao.getCreatedAt()
      );
   }
}
