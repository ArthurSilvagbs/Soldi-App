package com.github.ArthurSilvagbs.SoldiAPI.assinatura;

import com.github.ArthurSilvagbs.SoldiAPI.assinatura.dto.AssinaturaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.assinatura.dto.AssinaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.CartaoService;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.categoria.CategoriaService;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.FaturaService;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssinaturaService {

   private final AssinaturaRepository repository;
   private final AssinaturaMapper mapper;
   private final CartaoService cartaoService;
   private final CategoriaService categoriaService;
   private final FaturaService faturaService;

   @Transactional
   public AssinaturaResponseDTO cadastrarAssinatura(AssinaturaCreateDTO dto, JWTUserData userData) {
      CartaoResponseDTO cartao = cartaoService.buscarCartaoPorId(dto.idCartao(), userData);

      if (!categoriaService.verificarSeCategoriaExiste(dto.idCategoria(), userData)) {
         throw new EntidadeNaoEncontradaException("Categoria não encontrada.");
      }

      faturaService.verificarLimite(cartao, dto.valor());

      LocalDate hoje = LocalDate.now();
      Assinatura assinatura = mapper.mapearParaAssinatura(
         userData.idUsuario(), cobrancaMaisRecente(dto.primeiraCobranca(), hoje), dto);
      lancarCobrancasAte(hoje, assinatura, cartao);

      return mapper.mapearParaResponse(repository.saveAndFlush(assinatura));
   }

   @Transactional
   public List<AssinaturaResponseDTO> buscarAssinaturasDoCartao(UUID idCartao, JWTUserData userData) {
      lancarCobrancasPendentes(idCartao, userData);

      return repository.findByIdCartaoAndIdUser(idCartao, userData.idUsuario()).stream()
         .map(mapper::mapearParaResponse)
         .toList();
   }

   @Transactional
   public void cancelarAssinatura(UUID idAssinatura, JWTUserData userData) {
      Assinatura assinatura = repository.findByIdAssinaturaAndIdUser(idAssinatura, userData.idUsuario())
         .orElseThrow(() -> new EntidadeNaoEncontradaException("Assinatura não encontrada."));

      repository.delete(assinatura);
   }

   @Transactional
   public void lancarCobrancasPendentes(UUID idCartao, JWTUserData userData) {
      CartaoResponseDTO cartao = cartaoService.buscarCartaoPorId(idCartao, userData);
      LocalDate hoje = LocalDate.now();

      repository.findPendentesComTrava(idCartao, userData.idUsuario(), hoje)
         .forEach(assinatura -> lancarCobrancasAte(hoje, assinatura, cartao));
   }

   private void lancarCobrancasAte(LocalDate hoje, Assinatura assinatura, CartaoResponseDTO cartao) {
      while (!assinatura.getProximaCobranca().isAfter(hoje)) {
         faturaService.registrarCobranca(assinatura, cartao);
         assinatura.avancarCobranca();
      }
   }

   private LocalDate cobrancaMaisRecente(LocalDate primeiraCobranca, LocalDate hoje) {
      if (primeiraCobranca.isAfter(hoje)) {
         return primeiraCobranca;
      }

      YearMonth mesAtual = YearMonth.from(hoje);
      LocalDate cobrancaDoMes = diaDoMes(mesAtual, primeiraCobranca.getDayOfMonth());

      return cobrancaDoMes.isAfter(hoje)
         ? diaDoMes(mesAtual.minusMonths(1), primeiraCobranca.getDayOfMonth())
         : cobrancaDoMes;
   }

   private LocalDate diaDoMes(YearMonth mes, int dia) {
      return mes.atDay(Math.min(dia, mes.lengthOfMonth()));
   }
}
