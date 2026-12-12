package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.RendaCLT;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaResponseDTO;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RendaMapper {

   public Renda mapearParaRenda(UUID idUser, RendaCreateDTO dto) {
      return new Renda(
         idUser,
         dto.nome(),
         dto.descricao(),
         dto.valorLiquido(),
         dto.mesReferencia().withDayOfMonth(1)
      );
   }

   public RendaResponseDTO mapearParaResponse(Renda renda) {
      return new RendaResponseDTO(
         renda.getIdRenda(),
         renda.getIdUser(),
         renda.getNome(),
         renda.getDescricao(),
         renda.getValorLiquido(),
         renda.getMesReferencia(),
         renda.getCreatedAt(),
         renda instanceof RendaCLT ? "CLT" : "GENERICA"
      );
   }

}
