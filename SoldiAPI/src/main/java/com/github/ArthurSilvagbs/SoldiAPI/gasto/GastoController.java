package com.github.ArthurSilvagbs.SoldiAPI.gasto;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.dtos.ErrorResponse;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoUpdateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.paginacao.PaginacaoDTO;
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

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/gasto")
@RequiredArgsConstructor
@Tag(name = "Gastos", description = "Cadastro, consulta, atualização e exclusão de gastos do usuário autenticado.")
@SecurityRequirement(name = "bearerAuth")
public class GastoController {

    private final GastoService service;

    @Operation(summary = "Registrar gasto", description = "Cadastra um novo gasto vinculado ao usuário autenticado e a uma categoria existente.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Gasto cadastrado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = GastoResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados de entrada inválidos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = {
                    @ExampleObject(
                        name = "Dados inválidos",
                        value = """
                            {
                              "status": 400,
                              "error": "BAD_REQUEST",
                              "message": "valor: O valor deve ser maior que zero.",
                              "path": "/gasto",
                              "timestamp": "2026-09-29T12:40:00"
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Valor inválido",
                        value = """
                            {
                              "status": 400,
                              "error": "BAD_REQUEST",
                              "message": "Valor entregue é menor que 0 (zero).",
                              "path": "/gasto",
                              "timestamp": "2026-09-29T12:40:00"
                            }
                            """
                    )
                }
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Usuário ou categoria não encontrados",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = {
                    @ExampleObject(
                        name = "Usuário não encontrado",
                        value = """
                            {
                              "status": 404,
                              "error": "NOT_FOUND",
                              "message": "User não encontrado.",
                              "path": "/gasto",
                              "timestamp": "2026-09-29T12:40:00"
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Categoria não encontrada",
                        value = """
                            {
                              "status": 404,
                              "error": "NOT_FOUND",
                              "message": "Categoria não encontrada.",
                              "path": "/gasto",
                              "timestamp": "2026-09-29T12:40:00"
                            }
                            """
                    )
                }
            )
        )
    })
    @PostMapping
    public ResponseEntity<GastoResponseDTO> registrarGasto(
            @Valid @RequestBody GastoCreateDTO dto,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        GastoResponseDTO response = service.registrarGasto(dto, userData);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Buscar gasto por ID", description = "Retorna um gasto do usuário autenticado pelo seu identificador.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Gasto encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = GastoResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Gasto não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 404,
                      "error": "NOT_FOUND",
                      "message": "Gasto não encontrado",
                      "path": "/gasto/id-gasto/550e8400-e29b-41d4-a716-446655440000",
                      "timestamp": "2026-09-29T12:40:00"
                    }
                    """)
            )
        )
    })
    @GetMapping("/id-gasto/{id}")
    public ResponseEntity<GastoResponseDTO> buscarGastoPorId(
            @Parameter(description = "UUID do gasto", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        GastoResponseDTO response = service.buscarGastoPorId(id, userData);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Buscar gastos por valor", description = "Retorna a primeira página, com até 20 gastos do usuário autenticado com o valor informado, ordenados pela data decrescente.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Página de gastos retornada",
            useReturnTypeSchema = true
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Valor informado em formato inválido",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 400,
                      "error": "BAD_REQUEST",
                      "message": "Valor inválido para o parâmetro 'valor'.",
                      "path": "/gasto/valor/abc",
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
    @GetMapping("/valor/{valor}")
    public ResponseEntity<Page<GastoResponseDTO>> buscarGastoPorValor(
            @Parameter(description = "Valor do gasto", example = "150.00")
            @PathVariable("valor") BigDecimal valor,
            @ParameterObject @Valid PaginacaoDTO paginacao,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        Page<GastoResponseDTO> response = service.buscarGastoPorValor(valor, paginacao, userData);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Listar gastos", description = "Retorna uma página de gastos do usuário autenticado, ordenados pela data decrescente. Use pageNumber (começa em 1, padrão 1) e pageSize (1 a 50, padrão 20).")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Página de gastos retornada",
            useReturnTypeSchema = true
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        )
    })
    @GetMapping()
    public ResponseEntity<Page<GastoResponseDTO>> buscarTodosOsGastos(
            @ParameterObject @Valid PaginacaoDTO paginacao,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        Page<GastoResponseDTO> response = service.buscarTodosOsGastos(paginacao, userData);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Buscar gastos por categoria", description = "Retorna uma página de gastos do usuário autenticado na categoria informada, ordenados pela data decrescente. Use pageNumber (começa em 1, padrão 1) e pageSize (1 a 50, padrão 20).")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Página de gastos retornada",
            useReturnTypeSchema = true
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Categoria não encontrada",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 404,
                      "error": "NOT_FOUND",
                      "message": "Categoria não encontrada",
                      "path": "/gasto/id-categoria/550e8400-e29b-41d4-a716-446655440000",
                      "timestamp": "2026-09-29T12:40:00"
                    }
                    """)
            )
        )
    })
    @GetMapping("/id-categoria/{idCategoria}")
    public ResponseEntity<Page<GastoResponseDTO>> buscarGastosPorCategoria(
            @Parameter(description = "UUID da categoria", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable("idCategoria") UUID idCategoria,
            @ParameterObject @Valid PaginacaoDTO paginacao,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        Page<GastoResponseDTO> response = service.buscarTodosOsGastosPorCategoria(idCategoria, paginacao, userData);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Atualizar gasto por ID", description = "Altera categoria, descrição, valor e data de um gasto do usuário autenticado.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Gasto atualizado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = GastoResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados de entrada inválidos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = {
                    @ExampleObject(
                        name = "Dados inválidos",
                        value = """
                            {
                              "status": 400,
                              "error": "BAD_REQUEST",
                              "message": "valor: O valor deve ser maior que zero.",
                              "path": "/gasto/id-gasto/550e8400-e29b-41d4-a716-446655440000",
                              "timestamp": "2026-09-29T12:40:00"
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Valor inválido",
                        value = """
                            {
                              "status": 400,
                              "error": "BAD_REQUEST",
                              "message": "Valor entregue é menor que 0 (zero).",
                              "path": "/gasto/id-gasto/550e8400-e29b-41d4-a716-446655440000",
                              "timestamp": "2026-09-29T12:40:00"
                            }
                            """
                    )
                }
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Gasto ou categoria não encontrados",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = {
                    @ExampleObject(
                        name = "Gasto não encontrado",
                        value = """
                            {
                              "status": 404,
                              "error": "NOT_FOUND",
                              "message": "Gasto não encontrado.",
                              "path": "/gasto/id-gasto/550e8400-e29b-41d4-a716-446655440000",
                              "timestamp": "2026-09-29T12:40:00"
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Categoria não existente",
                        value = """
                            {
                              "status": 404,
                              "error": "NOT_FOUND",
                              "message": "Categoria não existente.",
                              "path": "/gasto/id-gasto/550e8400-e29b-41d4-a716-446655440000",
                              "timestamp": "2026-09-29T12:40:00"
                            }
                            """
                    )
                }
            )
        )
    })
    @PutMapping("/id-gasto/{id}")
    public ResponseEntity<GastoResponseDTO> editarGasto(
            @Parameter(description = "UUID do gasto", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable("id") UUID id,
            @Valid @RequestBody GastoUpdateDTO dto,
            @AuthenticationPrincipal JWTUserData userData
    ) {
        GastoResponseDTO response = service.editarGasto(id, dto, userData);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Excluir gasto por ID", description = "Exclui um gasto do usuário autenticado.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Gasto excluído",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Token inválido ou ausente",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Gasto não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(value = """
                    {
                      "status": 404,
                      "error": "NOT_FOUND",
                      "message": "Gassto não encontrado.",
                      "path": "/gasto/id-gasto/550e8400-e29b-41d4-a716-446655440000",
                      "timestamp": "2026-09-29T12:40:00"
                    }
                    """)
            )
        )
    })
    @DeleteMapping("/id-gasto/{id}")
    public ResponseEntity<Void> excluirGasto(
        @Parameter(description = "UUID do gasto", example = "550e8400-e29b-41d4-a716-446655440000")
        @PathVariable UUID id,
        @AuthenticationPrincipal JWTUserData userData
    ) {
        service.excluirGasto(id, userData);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
