package com.github.ArthurSilvagbs.SoldiAPI.fatura;

import com.github.ArthurSilvagbs.SoldiAPI.assinatura.Assinatura;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.CompraCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.FaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.ItemFaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoCreateDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class FaturaMapper {

   public ItemFatura mapearParaItem(Fatura fatura, UUID idCompra, int numeroParcela, BigDecimal valor, CompraCreateDTO dto) {
      return new ItemFatura(
         fatura.getIdUser(),
         fatura.getIdFatura(),
         idCompra,
         dto.idCategoria(),
         dto.descricao(),
         valor,
         dto.dataCompra(),
         numeroParcela,
         dto.parcelas(),
         false
      );
   }

   public ItemFatura mapearParaItem(Fatura fatura, Assinatura assinatura) {
      return new ItemFatura(
         fatura.getIdUser(),
         fatura.getIdFatura(),
         UUID.randomUUID(),
         assinatura.getIdCategoria(),
         assinatura.getDescricao(),
         assinatura.getValor(),
         assinatura.getProximaCobranca(),
         1,
         1,
         true
      );
   }

   public GastoCreateDTO mapearParaGasto(ItemFatura item, LocalDate dataPagamento) {
      String descricao = item.getTotalParcelas() == 1
         ? item.getDescricao()
         : "%s (%d/%d)".formatted(item.getDescricao(), item.getNumeroParcela(), item.getTotalParcelas());

      return new GastoCreateDTO(
         item.getIdCategoria(),
         descricao,
         item.getValor(),
         dataPagamento
      );
   }

   public ItemFaturaResponseDTO mapearParaResponse(ItemFatura item) {
      return new ItemFaturaResponseDTO(
         item.getIdItemFatura(),
         item.getIdFatura(),
         item.getIdCompra(),
         item.getIdCategoria(),
         item.getDescricao(),
         item.getValor(),
         item.getDataCompra(),
         item.getNumeroParcela(),
         item.getTotalParcelas(),
         item.isAssinatura()
      );
   }

   public FaturaResponseDTO mapearParaResponse(Fatura fatura, List<ItemFatura> itens) {
      BigDecimal total = itens.stream()
         .map(ItemFatura::getValor)
         .reduce(BigDecimal.ZERO, BigDecimal::add);

      return new FaturaResponseDTO(
         fatura.getIdFatura(),
         fatura.getIdCartao(),
         fatura.getDataVencimento(),
         fatura.isPaga(),
         fatura.getDataPagamento(),
         total,
         itens.stream().map(this::mapearParaResponse).toList()
      );
   }
}
