package com.github.ArthurSilvagbs.SoldiAPI.fatura;

import com.github.ArthurSilvagbs.SoldiAPI.assinatura.Assinatura;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.CartaoService;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.categoria.CategoriaService;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.FaturaJaPagaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.LimiteInsuficienteException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.CompraCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.FaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.ItemFaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.GastoService;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FaturaService {

   private final FaturaRepository repository;
   private final ItemFaturaRepository itemRepository;
   private final FaturaMapper mapper;
   private final CartaoService cartaoService;
   private final CategoriaService categoriaService;
   private final GastoService gastoService;

   @Transactional
   public List<ItemFaturaResponseDTO> registrarCompra(CompraCreateDTO dto, JWTUserData userData) {
      CartaoResponseDTO cartao = cartaoService.buscarCartaoPorId(dto.idCartao(), userData);

      if (!categoriaService.verificarSeCategoriaExiste(dto.idCategoria(), userData)) {
         throw new EntidadeNaoEncontradaException("Categoria não encontrada.");
      }

      verificarLimite(cartao, dto.valor());

      List<BigDecimal> valores = dividirEmParcelas(dto.valor(), dto.parcelas());
      YearMonth mesPrimeiraFatura = mesDaPrimeiraFatura(cartao, dto.dataCompra());
      UUID idCompra = UUID.randomUUID();
      List<ItemFatura> itens = new ArrayList<>();

      for (int numero = 1; numero <= dto.parcelas(); numero++) {
         Fatura fatura = buscarOuCriarFatura(cartao, mesPrimeiraFatura.plusMonths(numero - 1));

         if (fatura.isPaga()) {
            throw new FaturaJaPagaException("A fatura desta compra já foi paga.");
         }

         itens.add(mapper.mapearParaItem(fatura, idCompra, numero, valores.get(numero - 1), dto));
      }

      return itemRepository.saveAllAndFlush(itens).stream()
         .map(mapper::mapearParaResponse)
         .toList();
   }

   @Transactional
   public void registrarCobranca(Assinatura assinatura, CartaoResponseDTO cartao) {
      YearMonth mes = mesDaPrimeiraFatura(cartao, assinatura.getProximaCobranca());
      Fatura fatura = buscarOuCriarFatura(cartao, mes);

      while (fatura.isPaga()) {
         mes = mes.plusMonths(1);
         fatura = buscarOuCriarFatura(cartao, mes);
      }

      itemRepository.save(mapper.mapearParaItem(fatura, assinatura));
   }

   @Transactional(readOnly = true)
   public FaturaResponseDTO buscarFaturaPorId(UUID idFatura, JWTUserData userData) {
      Fatura fatura = buscarFaturaDoUser(idFatura, userData);

      return mapper.mapearParaResponse(fatura, itemRepository.findByIdsFatura(List.of(idFatura)));
   }

   @Transactional(readOnly = true)
   public List<FaturaResponseDTO> buscarFaturasDoCartao(UUID idCartao, JWTUserData userData) {
      cartaoService.buscarCartaoPorId(idCartao, userData);

      List<Fatura> faturas = repository.findByIdCartaoAndIdUser(idCartao, userData.idUsuario());
      List<UUID> idsFatura = faturas.stream().map(Fatura::getIdFatura).toList();
      Map<UUID, List<ItemFatura>> itensPorFatura = itemRepository.findByIdsFatura(idsFatura).stream()
         .collect(Collectors.groupingBy(ItemFatura::getIdFatura));

      return faturas.stream()
         .map(fatura -> mapper.mapearParaResponse(fatura, itensPorFatura.getOrDefault(fatura.getIdFatura(), List.of())))
         .toList();
   }

   @Transactional
   public FaturaResponseDTO pagarFatura(UUID idFatura, JWTUserData userData) {
      Fatura fatura = repository.findByIdFaturaAndIdUserComTrava(idFatura, userData.idUsuario())
         .orElseThrow(() -> new EntidadeNaoEncontradaException("Fatura não encontrada."));

      if (fatura.isPaga()) {
         throw new FaturaJaPagaException("Esta fatura já foi paga.");
      }

      LocalDate dataPagamento = LocalDate.now();
      List<ItemFatura> itens = itemRepository.findByIdsFatura(List.of(idFatura));

      itens.forEach(item -> gastoService.registrarGasto(mapper.mapearParaGasto(item, dataPagamento), userData));
      fatura.pagar(dataPagamento);

      return mapper.mapearParaResponse(repository.saveAndFlush(fatura), itens);
   }

   @Transactional
   public void excluirCompra(UUID idCompra, JWTUserData userData) {
      List<ItemFatura> itens = itemRepository.findByIdCompraAndIdUser(idCompra, userData.idUsuario());

      if (itens.isEmpty()) {
         throw new EntidadeNaoEncontradaException("Compra não encontrada.");
      }

      List<UUID> idsFatura = itens.stream().map(ItemFatura::getIdFatura).toList();
      List<Fatura> faturas = repository.findAllById(idsFatura);

      if (faturas.stream().anyMatch(Fatura::isPaga)) {
         throw new FaturaJaPagaException("A compra possui parcela paga e não pode ser excluída.");
      }

      itemRepository.deleteAllInBatch(itens);
      excluirFaturasVazias(faturas, idsFatura);
   }

   @Transactional(readOnly = true)
   public void verificarLimite(CartaoResponseDTO cartao, BigDecimal valorCompra) {
      BigDecimal emAberto = itemRepository.sumValorEmAbertoByIdCartao(cartao.idCartao());

      if (emAberto.add(valorCompra).compareTo(cartao.limite()) > 0) {
         throw new LimiteInsuficienteException("Limite do cartão insuficiente.");
      }
   }

   private void excluirFaturasVazias(List<Fatura> faturas, List<UUID> idsFatura) {
      Set<UUID> idsComItens = itemRepository.findByIdsFatura(idsFatura).stream()
         .map(ItemFatura::getIdFatura)
         .collect(Collectors.toSet());

      repository.deleteAllInBatch(faturas.stream()
         .filter(fatura -> !idsComItens.contains(fatura.getIdFatura()))
         .toList());
   }

   private List<BigDecimal> dividirEmParcelas(BigDecimal valorTotal, int parcelas) {
      BigDecimal valorParcela = valorTotal.divide(BigDecimal.valueOf(parcelas), 2, RoundingMode.DOWN);

      if (valorParcela.signum() == 0) {
         throw new ValorInvalidoException("O valor da compra é baixo demais para o número de parcelas.");
      }

      BigDecimal centavosRestantes = valorTotal.subtract(valorParcela.multiply(BigDecimal.valueOf(parcelas)));
      List<BigDecimal> valores = new ArrayList<>();
      valores.add(valorParcela.add(centavosRestantes));

      for (int numero = 2; numero <= parcelas; numero++) {
         valores.add(valorParcela);
      }

      return valores;
   }

   private YearMonth mesDaPrimeiraFatura(CartaoResponseDTO cartao, LocalDate dataCompra) {
      YearMonth mesCompra = YearMonth.from(dataCompra);
      boolean comprouAposFechamento = dataCompra.isAfter(diaDoMes(mesCompra, cartao.diaFechamento()));
      YearMonth mesFechamento = comprouAposFechamento ? mesCompra.plusMonths(1) : mesCompra;
      boolean venceNoMesDoFechamento = cartao.diaVencimento() > cartao.diaFechamento();

      return venceNoMesDoFechamento ? mesFechamento : mesFechamento.plusMonths(1);
   }

   private Fatura buscarOuCriarFatura(CartaoResponseDTO cartao, YearMonth mes) {
      return repository.findByIdCartaoNoPeriodo(cartao.idCartao(), mes.atDay(1), mes.plusMonths(1).atDay(1))
         .orElseGet(() -> repository.save(
            new Fatura(cartao.idUser(), cartao.idCartao(), diaDoMes(mes, cartao.diaVencimento()))));
   }

   private LocalDate diaDoMes(YearMonth mes, int dia) {
      return mes.atDay(Math.min(dia, mes.lengthOfMonth()));
   }

   private Fatura buscarFaturaDoUser(UUID idFatura, JWTUserData userData) {
      return repository.findByIdFaturaAndIdUser(idFatura, userData.idUsuario())
         .orElseThrow(() -> new EntidadeNaoEncontradaException("Fatura não encontrada."));
   }
}
