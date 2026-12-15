package com.github.ArthurSilvagbs.SoldiAPI.renda.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RendaUpdateDTO(

   @NotBlank(message = "O nome é obrigatório.")
   @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres.")
   String nome,

   @NotBlank(message = "A descrição é obrigatória.")
   @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
   String descricao,

   @NotNull(message = "O valor líquido é obrigatório.")
   @DecimalMin(value = "0.0", inclusive = false, message = "O valor líquido deve ser maior que zero.")
   @Digits(integer = 17, fraction = 2, message = "O valor líquido deve ter no máximo duas casas decimais.")
   BigDecimal valorLiquido,

   @NotNull(message = "O mês de referência é obrigatório.")
   LocalDate mesReferencia,

   LocalDate mesFim,

   LocalDate aplicarAPartirDe
) {
}
