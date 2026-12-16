package com.github.ArthurSilvagbs.SoldiAPI.fatura;

import com.github.ArthurSilvagbs.SoldiAPI.assinatura.AssinaturaService;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.dtos.ErrorResponse;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.CompraCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.FaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.fatura.dto.ItemFaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/fatura")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Fatura", description = "Compras no cartão, consulta e pagamento de faturas do usuário autenticado.")
public class FaturaController {

   private final FaturaService service;
   private final AssinaturaService assinaturaService;

   @Operation(summary = "Registrar compra no cartão", description = "Distribui a compra nas faturas do cartão, com um item por parcela. A compra só vira gasto quando a fatura é paga.")
   @ApiResponse(responseCode = "201", description = "Compra registrada", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Cartão ou categoria não encontrados", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "409", description = "Limite insuficiente ou fatura já paga", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @PostMapping("/compra")
   public ResponseEntity<List<ItemFaturaResponseDTO>> registrarCompra(
      @Valid @RequestBody CompraCreateDTO dto,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarCompra(dto, userData));
   }

   @Operation(summary = "Excluir compra", description = "Exclui todas as parcelas de uma compra. Não é permitido quando alguma parcela já foi paga. Faturas que ficarem sem itens também são excluídas.")
   @ApiResponse(responseCode = "204", description = "Compra excluída", content = @Content)
   @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Compra não encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "409", description = "Compra com parcela já paga", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @DeleteMapping("/compra/{idCompra}")
   public ResponseEntity<Void> excluirCompra(
      @PathVariable("idCompra") UUID idCompra,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      service.excluirCompra(idCompra, userData);
      return ResponseEntity.noContent().build();
   }

   @Operation(summary = "Buscar fatura por ID", description = "Retorna uma fatura do usuário autenticado com os itens e o total.")
   @ApiResponse(responseCode = "200", description = "Fatura encontrada", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Fatura não encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @GetMapping("/{id}")
   public ResponseEntity<FaturaResponseDTO> buscarFaturaPorId(
      @PathVariable("id") UUID id,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      return ResponseEntity.ok(service.buscarFaturaPorId(id, userData));
   }

   @Operation(summary = "Listar faturas do cartão", description = "Retorna as faturas do cartão em ordem de vencimento, incluindo as dos próximos meses. Antes, lança as cobranças pendentes das assinaturas. Sem faturas, retorna uma lista vazia.")
   @ApiResponse(responseCode = "200", description = "Faturas listadas", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Cartão não encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @GetMapping("/cartao/{idCartao}")
   public ResponseEntity<List<FaturaResponseDTO>> buscarFaturasDoCartao(
      @PathVariable("idCartao") UUID idCartao,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      assinaturaService.lancarCobrancasPendentes(idCartao, userData);
      return ResponseEntity.ok(service.buscarFaturasDoCartao(idCartao, userData));
   }

   @Operation(summary = "Pagar fatura", description = "Marca a fatura como paga e registra um gasto por item, com a data do dia do pagamento.")
   @ApiResponse(responseCode = "200", description = "Fatura paga", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Fatura não encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "409", description = "Fatura já paga", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @PostMapping("/{id}/pagar")
   public ResponseEntity<FaturaResponseDTO> pagarFatura(
      @PathVariable("id") UUID id,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      return ResponseEntity.ok(service.pagarFatura(id, userData));
   }
}
