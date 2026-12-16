package com.github.ArthurSilvagbs.SoldiAPI.assinatura;

import com.github.ArthurSilvagbs.SoldiAPI.assinatura.dto.AssinaturaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.assinatura.dto.AssinaturaResponseDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class AssinaturaMapper {

   public Assinatura mapearParaAssinatura(UUID idUser, LocalDate proximaCobranca, AssinaturaCreateDTO dto) {
      return new Assinatura(
         idUser,
         dto.idCartao(),
         dto.idCategoria(),
         dto.descricao(),
         dto.valor(),
         dto.primeiraCobranca().getDayOfMonth(),
         proximaCobranca
      );
   }

   public AssinaturaResponseDTO mapearParaResponse(Assinatura assinatura) {
      return new AssinaturaResponseDTO(
         assinatura.getIdAssinatura(),
         assinatura.getIdCartao(),
         assinatura.getIdCategoria(),
         assinatura.getDescricao(),
         assinatura.getValor(),
         assinatura.getProximaCobranca()
      );
   }
}
