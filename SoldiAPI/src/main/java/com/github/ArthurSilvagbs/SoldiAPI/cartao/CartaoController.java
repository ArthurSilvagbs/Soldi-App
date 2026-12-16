package com.github.ArthurSilvagbs.SoldiAPI.cartao;

import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.cartao.dto.CartaoUpdateDTO;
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
@RequestMapping("/cartao")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Cartão", description = "Cadastro, consulta, atualização e exclusão de cartões do usuário autenticado.")
public class CartaoController {

   private final CartaoService service;

   @Operation(summary = "Cadastrar cartão", description = "Cadastra um cartão de crédito vinculado ao usuário autenticado.")
   @ApiResponse(responseCode = "201", description = "Cartão cadastrado", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @PostMapping
   public ResponseEntity<CartaoResponseDTO> cadastrarCartao(
      @Valid @RequestBody CartaoCreateDTO dto,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrarCartao(dto, userData));
   }

   @Operation(summary = "Buscar cartão por ID", description = "Retorna um cartão do usuário autenticado.")
   @ApiResponse(responseCode = "200", description = "Cartão encontrado", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Cartão não encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @GetMapping("/{id}")
   public ResponseEntity<CartaoResponseDTO> buscarCartaoPorId(
      @PathVariable("id") UUID id,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      return ResponseEntity.ok(service.buscarCartaoPorId(id, userData));
   }

   @Operation(summary = "Listar cartões", description = "Retorna os cartões do usuário autenticado em ordem de nome. Sem cartões, retorna uma lista vazia.")
   @ApiResponse(responseCode = "200", description = "Cartões listados", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @GetMapping
   public ResponseEntity<List<CartaoResponseDTO>> buscarCartoesDoUser(
      @AuthenticationPrincipal JWTUserData userData
   ) {
      return ResponseEntity.ok(service.buscarCartoesDoUser(userData));
   }

   @Operation(summary = "Atualizar cartão", description = "Altera nome, limite, dia de fechamento, dia de vencimento e cor de um cartão do usuário autenticado.")
   @ApiResponse(responseCode = "200", description = "Cartão atualizado", useReturnTypeSchema = true)
   @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Cartão não encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @PutMapping("/{id}")
   public ResponseEntity<CartaoResponseDTO> editarCartao(
      @PathVariable("id") UUID id,
      @Valid @RequestBody CartaoUpdateDTO dto,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      return ResponseEntity.ok(service.editarCartao(id, dto, userData));
   }

   @Operation(summary = "Excluir cartão", description = "Exclui um cartão do usuário autenticado.")
   @ApiResponse(responseCode = "204", description = "Cartão excluído", content = @Content)
   @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
   @ApiResponse(responseCode = "404", description = "Cartão não encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @ApiResponse(responseCode = "409", description = "Cartão possui faturas", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> excluirCartao(
      @PathVariable("id") UUID id,
      @AuthenticationPrincipal JWTUserData userData
   ) {
      service.excluirCartao(id, userData);
      return ResponseEntity.noContent().build();
   }
}
