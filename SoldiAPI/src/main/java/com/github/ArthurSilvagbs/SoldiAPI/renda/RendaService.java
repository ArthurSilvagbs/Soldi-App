package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.RendaCLT;
import com.github.ArthurSilvagbs.SoldiAPI.paginacao.PaginacaoDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaTotalPorMesDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaUpdateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import com.github.ArthurSilvagbs.SoldiAPI.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RendaService {

   private final RendaRepository repository;
   private final RendaMapper mapper;
   private final UserService userService;

   @Transactional
   public RendaResponseDTO registrarRenda(RendaCreateDTO dto, JWTUserData userData) {

      if (dto.valorLiquido().compareTo(BigDecimal.ZERO) <= 0) {
         throw new IllegalArgumentException("O valor inserido não pode ser menor que 0 (zero).");
      }

      Renda renda = repository.saveAndFlush(mapper.mapearParaRenda(userData.idUsuario(), dto));

      renda.setMesReferencia(dto.mesReferencia().withDayOfMonth(1));

      return mapper.mapearParaResponse(renda);
   }

   @Transactional(readOnly = true)
   public RendaResponseDTO buscarRendaPorId(UUID id, JWTUserData userData) {
      Renda renda = repository.findByIdRendaAndIdUser(id, userData.idUsuario())
         .orElseThrow(() -> new EntidadeNaoEncontradaException("Renda não encontrada."));

      return mapper.mapearParaResponse(renda);
   }

   @Transactional(readOnly = true)
   public Page<RendaResponseDTO> listarRendas(PaginacaoDTO paginacao, JWTUserData userData) {

      Pageable pg = paginacao.paraPageable(Sort.by("valorLiquido").descending());
      Page<Renda> listaPaginada = repository.findByIdUser(userData.idUsuario(), pg);

      return listaPaginada.map(mapper::mapearParaResponse);
   }

   @Transactional(readOnly = true)
   public BigDecimal somaRendaMesAtual(LocalDate inicio, LocalDate fim, UUID idUser) {
      return repository.sumRendaMesAtualByIdUser(inicio, fim, idUser);
   }

   @Transactional(readOnly = true)
   public List<RendaTotalPorMesDTO> totalPorMesNoPeriodo(LocalDate inicio, LocalDate fim, UUID idUser) {
      return repository.totalPorMesNoPeriodo(inicio, fim, idUser);
   }

   @Transactional
   public RendaResponseDTO editarRenda(RendaUpdateDTO dto, UUID idRenda, JWTUserData userData) {
      Renda renda = repository.findByIdRendaAndIdUser(idRenda, userData.idUsuario())
         .orElseThrow(() -> new EntidadeNaoEncontradaException("Renda não encontrada."));

      // O líquido da CLT é calculado. Editar por aqui deixaria o valor diferente dos descontos.
      if (renda instanceof RendaCLT) {
         throw new ValorInvalidoException("Renda CLT deve ser editada em /renda/clt.");
      }

      if (dto.valorLiquido().compareTo(BigDecimal.ZERO) <= 0) {
         throw new IllegalArgumentException("O valor inserido não pode ser menor que 0 (zero).");
      }

      renda.setNome(dto.nome());
      renda.setDescricao(dto.descricao());
      renda.setValorLiquido(dto.valorLiquido());
      renda.setMesReferencia(dto.mesReferencia().withDayOfMonth(1));

      repository.saveAndFlush(renda);

      return mapper.mapearParaResponse(renda);
   }

   @Transactional
   public void excluirRendaPorId(UUID idRenda, JWTUserData userData) {
      Renda renda = repository.findByIdRendaAndIdUser(idRenda, userData.idUsuario())
         .orElseThrow(() -> new EntidadeNaoEncontradaException("Renda não encontrada."));

      repository.delete(renda);
   }

}
