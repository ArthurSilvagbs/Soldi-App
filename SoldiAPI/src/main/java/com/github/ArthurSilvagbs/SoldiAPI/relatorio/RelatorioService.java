package com.github.ArthurSilvagbs.SoldiAPI.relatorio;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.GastoService;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoTotalPorMesDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.DespesaPorCategoriaMesResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.EvolucaoMensalResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.ResumoDespesasMesResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.ResumoReceitasMesResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.RendaService;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaTotalPorMesDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class RelatorioService {

   private static final int MES_MINIMO = 1;
   private static final int MES_MAXIMO = 12;
   private static final int ANO_MINIMO = 2000;
   private static final int ANO_MAXIMO = 2100;

   private final GastoService gastoService;
   private final RendaService rendaService;

   @Transactional(readOnly = true)
   public ResumoDespesasMesResponseDTO resumoDespesasMesAtual(JWTUserData userData) {
      YearMonth mes = YearMonth.now();
      LocalDate inicio = mes.atDay(1);
      LocalDate fim = mes.plusMonths(1).atDay(1);

      BigDecimal valor = gastoService.somaGastoMesAtual(inicio, fim, userData.idUsuario());

      return new ResumoDespesasMesResponseDTO(valor);
   }

   @Transactional(readOnly = true)
   public ResumoReceitasMesResponseDTO resumoReceitasMesResponseDTO(JWTUserData userData) {
      YearMonth mes = YearMonth.now();
      LocalDate inicio = mes.atDay(1);
      LocalDate fim = mes.plusMonths(1).atDay(1);

      BigDecimal valor = rendaService.somaRendaMesAtual(inicio, fim, userData.idUsuario());

      return new ResumoReceitasMesResponseDTO(valor);
   }

   @Transactional(readOnly = true)
   public List<DespesaPorCategoriaMesResponseDTO> resumoDespesasPorCategoria(int mes, int ano, JWTUserData userData) {
      validarMes(mes);
      validarAno(ano);

      YearMonth mesEscolhido = YearMonth.of(ano, mes);
      return despesasPorCategoriaNoPeriodo(mesEscolhido.atDay(1), mesEscolhido.plusMonths(1).atDay(1), userData);
   }

   @Transactional(readOnly = true)
   public List<DespesaPorCategoriaMesResponseDTO> resumoDespesasAnualPorCategoria(int ano, JWTUserData userData) {
      validarAno(ano);

      LocalDate inicio = LocalDate.of(ano, 1, 1);
      return despesasPorCategoriaNoPeriodo(inicio, inicio.plusYears(1), userData);
   }

   @Transactional(readOnly = true)
   public List<EvolucaoMensalResponseDTO> evolucaoAnual(int ano, JWTUserData userData) {
      validarAno(ano);

      LocalDate inicio = LocalDate.of(ano, 1, 1);
      LocalDate fim = inicio.plusYears(1);
      UUID idUser = userData.idUsuario();

      Map<Integer, BigDecimal> despesas = gastoService.totalPorMesNoPeriodo(inicio, fim, idUser).stream()
         .collect(Collectors.toMap(GastoTotalPorMesDTO::mes, GastoTotalPorMesDTO::total));
      Map<Integer, BigDecimal> receitas = rendaService.totalPorMesNoPeriodo(inicio, fim, idUser).stream()
         .collect(Collectors.toMap(RendaTotalPorMesDTO::mes, RendaTotalPorMesDTO::total));

      return IntStream.rangeClosed(MES_MINIMO, MES_MAXIMO)
         .mapToObj(mes -> {
            BigDecimal receita = receitas.getOrDefault(mes, BigDecimal.ZERO);
            BigDecimal despesa = despesas.getOrDefault(mes, BigDecimal.ZERO);
            return new EvolucaoMensalResponseDTO(mes, receita, despesa, receita.subtract(despesa));
         })
         .toList();
   }

   private List<DespesaPorCategoriaMesResponseDTO> despesasPorCategoriaNoPeriodo(
      LocalDate inicio, LocalDate fim, JWTUserData userData
   ) {
      return gastoService.totalPorCategoriaNoPeriodo(inicio, fim, userData.idUsuario()).stream()
         .map(t -> new DespesaPorCategoriaMesResponseDTO(t.idCategoria(), t.nomeCategoria(), t.total()))
         .toList();
   }

   private void validarMes(int mes) {
      if (mes < MES_MINIMO || mes > MES_MAXIMO) {
         throw new ValorInvalidoException("O mês deve estar entre 1 e 12.");
      }
   }

   private void validarAno(int ano) {
      if (ano < ANO_MINIMO || ano > ANO_MAXIMO) {
         throw new ValorInvalidoException("O ano deve estar entre " + ANO_MINIMO + " e " + ANO_MAXIMO + ".");
      }
   }
}
