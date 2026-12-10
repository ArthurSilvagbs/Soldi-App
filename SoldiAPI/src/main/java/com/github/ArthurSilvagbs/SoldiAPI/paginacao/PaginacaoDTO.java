package com.github.ArthurSilvagbs.SoldiAPI.paginacao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public record PaginacaoDTO(
   @Schema(description = "Número da página, começando em 1", example = "1", defaultValue = "1")
   @Min(value = 1, message = "O número da página deve ser no mínimo 1.")
   Integer pageNumber,

   @Schema(description = "Quantidade de itens por página", example = "20", defaultValue = "20")
   @Min(value = 1, message = "O tamanho da página deve ser no mínimo 1.")
   @Max(value = 50, message = "O tamanho da página deve ser no máximo 50.")
   Integer pageSize
) {

   public static final int PAGE_NUMBER_PADRAO = 1;
   public static final int PAGE_SIZE_PADRAO = 20;

   public PaginacaoDTO {
      pageNumber = pageNumber == null ? PAGE_NUMBER_PADRAO : pageNumber;
      pageSize = pageSize == null ? PAGE_SIZE_PADRAO : pageSize;
   }

   public Pageable paraPageable(Sort sort) {
      return PageRequest.of(pageNumber - 1, pageSize, sort);
   }
}
