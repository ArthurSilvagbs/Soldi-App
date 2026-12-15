package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.dtos.ErrorResponse;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.AjusteValesDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTUpdateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/renda/clt")
@RequiredArgsConstructor
@Tag(name = "Rendas CLT", description = "Cadastro, consulta e atualização de rendas CLT. A exclusão é feita em /renda.")
@SecurityRequirement(name = "bearerAuth")
public class RendaCLTController {

    private final RendaCLTService service;

    @Operation(summary = "Registrar renda CLT", description = "Só o salário bruto é obrigatório entre os valores. INSS, IRRF e vale-transporte são calculados.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Renda cadastrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RendaCLTResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content)
    })
    @PostMapping
    public ResponseEntity<RendaCLTResponseDTO> registrarRenda(
            @Valid @RequestBody RendaCLTCreateDTO dto,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarRenda(dto, userData));
    }

    @Operation(summary = "Buscar renda CLT por ID", description = "Retorna a renda com os valores recebidos e os descontos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Renda encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RendaCLTResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Renda não encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/id-renda/{id}")
    public ResponseEntity<RendaCLTResponseDTO> buscarRendaPorId(
            @PathVariable("id") UUID id,
            @RequestParam(name = "mes", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mes,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        return ResponseEntity.ok(service.buscarRendaPorId(id, mes, userData));
    }

    @Operation(summary = "Ajustar os vales de um mês", description = "Define o total de vale-refeição e vale-transporte de um mês. Campo vazio volta ao cálculo automático.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ajuste salvo",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RendaCLTResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Renda não encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/id-renda/{id}/ajustes/{mes}")
    public ResponseEntity<RendaCLTResponseDTO> ajustarVales(
            @PathVariable("id") UUID id,
            @PathVariable("mes") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mes,
            @Valid @RequestBody AjusteValesDTO dto,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        return ResponseEntity.ok(service.ajustarVales(id, mes, dto, userData));
    }

    @Operation(summary = "Atualizar renda CLT por ID", description = "Substitui os valores e recalcula os descontos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Renda atualizada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RendaCLTResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token inválido ou ausente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Renda não encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/id-renda/{id}")
    public ResponseEntity<RendaCLTResponseDTO> editarRenda(
            @PathVariable("id") UUID id,
            @Valid @RequestBody RendaCLTUpdateDTO dto,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        return ResponseEntity.ok(service.editarRenda(dto, id, userData));
    }
}
