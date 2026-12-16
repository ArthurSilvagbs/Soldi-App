package com.github.ArthurSilvagbs.SoldiAPI.assinatura;

import com.github.ArthurSilvagbs.SoldiAPI.assinatura.dto.AssinaturaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.assinatura.dto.AssinaturaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.dtos.ErrorResponse;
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
@RequestMapping("/assinatura")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Assinatura", description = "Cobranças mensais no cartão do usuário autenticado.")
public class AssinaturaController {

   private final AssinaturaService service;

   @Operation(summary = "Cadastrar assinatura", description = "Cadastra uma cobrança mensal no cartão. Com a primeira cobrança no passado, lança na fatura somente a mais recente.")
   @ApiResponse(responseCode = "201", description = "Assinatura cadastrada", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Cartão ou categoria não encontrados", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "409", description = "Limite insuficiente", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @PostMapping
   public ResponseEntity<AssinaturaResponseDTO> cadastrarAssinatura(
      @Valid @RequestBody AssinaturaCreateDTO dto,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrarAssinatura(dto, userData));
   }

   @Operation(summary = "Listar assinaturas do cartão", description = "Retorna as assinaturas ativas do cartão. Sem assinaturas, retorna uma lista vazia.")
   @ApiResponse(responseCode = "200", description = "Assinaturas listadas", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Cartão não encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @GetMapping("/cartao/{idCartao}")
   public ResponseEntity<List<AssinaturaResponseDTO>> buscarAssinaturasDoCartao(
      @PathVariable("idCartao") UUID idCartao,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      return ResponseEntity.ok(service.buscarAssinaturasDoCartao(idCartao, userData));
   }

   @Operation(summary = "Cancelar assinatura", description = "Encerra as próximas cobranças. As cobranças já lançadas permanecem nas faturas.")
   @ApiResponse(responseCode = "204", description = "Assinatura cancelada", content = @Content)
   @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Assinatura não encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> cancelarAssinatura(
      @PathVariable("id") UUID id,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      service.cancelarAssinatura(id, userData);
      return ResponseEntity.noContent().build();
   }
}
