package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.dtos.ErrorResponse;
import com.github.ArthurSilvagbs.SoldiAPI.paginacao.PaginacaoDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaUpdateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/renda")
@RequiredArgsConstructor
@Tag(name = "Rendas", description = "Cadastro, consulta, atualização e exclusão de rendas do usuário autenticado.")
@SecurityRequirement(name = "bearerAuth")
public class RendaController {

    private final RendaService service;

    @Operation(summary = "Registrar renda", description = "Cadastra uma nova renda do usuário autenticado. O mês de referência é sempre gravado no dia 1.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Renda cadastrada",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RendaResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados de entrada inválidos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 400,
                      "error": "BAD_REQUEST",
                      "message": "valorLiquido: O valor líquido deve ser maior que zero.",
                      "path": "/renda",
                      "timestamp": "2026-09-29T12:40:00"
                    }
                    """)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        )
    })
    @PostMapping
    public ResponseEntity<RendaResponseDTO> registrarRenda(
            @Valid @RequestBody RendaCreateDTO dto,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        RendaResponseDTO response = service.registrarRenda(dto, userData);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Buscar renda por ID", description = "Retorna uma renda do usuário autenticado pelo seu identificador.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Renda encontrada",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RendaResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Identificador em formato inválido",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 400,
                      "error": "BAD_REQUEST",
                      "message": "Valor inválido para o parâmetro 'id'.",
                      "path": "/renda/id-renda/abc",
                      "timestamp": "2026-09-29T12:40:00"
                    }
                    """)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Renda não encontrada",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 404,
                      "error": "NOT_FOUND",
                      "message": "Renda não encontrada.",
                      "path": "/renda/id-renda/550e8400-e29b-41d4-a716-446655440000",
                      "timestamp": "2026-09-29T12:40:00"
                    }
                    """)
            )
        )
    })
    @GetMapping("/id-renda/{id}")
    public ResponseEntity<RendaResponseDTO> buscarRendaPorId(
            @Parameter(description = "UUID da renda", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        RendaResponseDTO response = service.buscarRendaPorId(id, userData);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Listar rendas", description = "Retorna uma página de rendas do usuário autenticado, ordenadas pelo valor líquido decrescente. Use pageNumber (começa em 1, padrão 1) e pageSize (1 a 50, padrão 20).")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Página de rendas retornada",
            useReturnTypeSchema = true
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        )
    })
    @GetMapping
    public ResponseEntity<Page<RendaResponseDTO>> listarRendas(
            @ParameterObject @Valid PaginacaoDTO paginacao,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        Page<RendaResponseDTO> response = service.listarRendas(paginacao, userData);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Atualizar renda por ID", description = "Altera nome, descrição, valor líquido e mês de referência de uma renda do usuário autenticado.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Renda atualizada",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RendaResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados de entrada inválidos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 400,
                      "error": "BAD_REQUEST",
                      "message": "valorLiquido: O valor líquido deve ser maior que zero.",
                      "path": "/renda/id-renda/550e8400-e29b-41d4-a716-446655440000",
                      "timestamp": "2026-09-29T12:40:00"
                    }
                    """)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Renda não encontrada",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 404,
                      "error": "NOT_FOUND",
                      "message": "Renda não encontrada.",
                      "path": "/renda/id-renda/550e8400-e29b-41d4-a716-446655440000",
                      "timestamp": "2026-09-29T12:40:00"
                    }
                    """)
            )
        )
    })
    @PutMapping("/id-renda/{id}")
    public ResponseEntity<RendaResponseDTO> editarRenda(
            @Parameter(description = "UUID da renda", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable("id") UUID id,
            @Valid @RequestBody RendaUpdateDTO dto,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        RendaResponseDTO response = service.editarRenda(dto, id, userData);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Excluir renda por ID", description = "Exclui uma renda do usuário autenticado.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Renda excluída",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Renda não encontrada",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 404,
                      "error": "NOT_FOUND",
                      "message": "Renda não encontrada.",
                      "path": "/renda/id-renda/550e8400-e29b-41d4-a716-446655440000",
                      "timestamp": "2026-09-29T12:40:00"
                    }
                    """)
            )
        )
    })
    @DeleteMapping("/id-renda/{id}")
    public ResponseEntity<Void> excluirRenda(
            @Parameter(description = "UUID da renda", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        service.excluirRendaPorId(id, userData);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
