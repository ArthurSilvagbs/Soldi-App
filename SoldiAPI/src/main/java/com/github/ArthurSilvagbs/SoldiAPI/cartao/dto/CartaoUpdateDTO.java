package com.github.ArthurSilvagbs.SoldiAPI.cartao.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CartaoUpdateDTO(

   @NotBlank(message = "O nome é obrigatório.")
   @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres.")
   String nome,

   @NotNull(message = "O limite é obrigatório.")
   @Positive(message = "O limite deve ser maior que zero.")
   @Digits(integer = 17, fraction = 2, message = "O limite deve ter no máximo 17 dígitos inteiros e 2 casas decimais.")
   BigDecimal limite,

   @NotNull(message = "O dia de fechamento é obrigatório.")
   @Min(value = 1, message = "O dia de fechamento deve estar entre 1 e 31.")
   @Max(value = 31, message = "O dia de fechamento deve estar entre 1 e 31.")
   Integer diaFechamento,

   @NotNull(message = "O dia de vencimento é obrigatório.")
   @Min(value = 1, message = "O dia de vencimento deve estar entre 1 e 31.")
   @Max(value = 31, message = "O dia de vencimento deve estar entre 1 e 31.")
   Integer diaVencimento,

   @NotNull(message = "A cor é obrigatória.")
   @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "A cor deve estar no formato #RRGGBB.")
   String cor
) {
}
