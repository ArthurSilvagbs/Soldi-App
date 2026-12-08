package com.github.ArthurSilvagbs.SoldiAPI.relatorio;

import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.DespesaPorCategoriaMesResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.EvolucaoMensalResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.ResumoDespesasMesResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.relatorio.dto.ResumoReceitasMesResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/relatorio")
@RequiredArgsConstructor
public class RelatorioController {

   private final RelatorioService relatorioService;

   @GetMapping("/despesas-mes-atual")
   public ResponseEntity<ResumoDespesasMesResponseDTO> sumDespesasMesAtual(
      @AuthenticationPrincipal JWTUserData userData
   ) {
      ResumoDespesasMesResponseDTO response = relatorioService.resumoDespesasMesAtual(userData);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @GetMapping("/receitas-mes-atual")
   public ResponseEntity<ResumoReceitasMesResponseDTO> sumReceitasMesAtual(
      @AuthenticationPrincipal JWTUserData userData
   ) {
      ResumoReceitasMesResponseDTO response = relatorioService.resumoReceitasMesResponseDTO(userData);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @GetMapping("/despesas-por-categoria")
   public ResponseEntity<List<DespesaPorCategoriaMesResponseDTO>> despesasPorCategoria(
      @RequestParam int mes,
      @RequestParam int ano,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      List<DespesaPorCategoriaMesResponseDTO> response = relatorioService.resumoDespesasPorCategoria(mes, ano, userData);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @GetMapping("/despesas-anual-por-categoria")
   public ResponseEntity<List<DespesaPorCategoriaMesResponseDTO>> despesasAnualPorCategoria(
      @RequestParam int ano,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      List<DespesaPorCategoriaMesResponseDTO> response = relatorioService.resumoDespesasAnualPorCategoria(ano, userData);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }

   @GetMapping("/evolucao-anual")
   public ResponseEntity<List<EvolucaoMensalResponseDTO>> evolucaoAnual(
      @RequestParam int ano,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      List<EvolucaoMensalResponseDTO> response = relatorioService.evolucaoAnual(ano, userData);
      return ResponseEntity.status(HttpStatus.OK).body(response);
   }
}
