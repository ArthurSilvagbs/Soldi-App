package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.RendaCLT;
import com.github.ArthurSilvagbs.SoldiAPI.paginacao.PaginacaoDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaResponseDTO;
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
import java.time.YearMonth;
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

      Renda renda = mapper.mapearParaRenda(userData.idUsuario(), dto);
      validarMesFim(renda);

      return mapper.mapearParaResponse(repository.saveAndFlush(renda));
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
   public BigDecimal somaRendaDoMes(LocalDate mes, UUID idUser) {
      BigDecimal total = BigDecimal.ZERO;
      for (Renda renda : repository.findAtivasNoMes(mes, idUser)) {
         total = total.add(renda.liquidoDoMes(YearMonth.from(mes)));
      }
      return total;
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

      LocalDate vigencia = mapper.primeiroDiaDoMes(dto.aplicarAPartirDe());
      if (vigencia != null && vigencia.isAfter(renda.getMesReferencia())) {
         return dividirRenda(renda, dto, vigencia, userData);
      }

      renda.setNome(dto.nome());
      renda.setDescricao(dto.descricao());
      renda.setValorLiquido(dto.valorLiquido());
      renda.setMesReferencia(dto.mesReferencia().withDayOfMonth(1));
      renda.setMesFim(mapper.primeiroDiaDoMes(dto.mesFim()));
      validarMesFim(renda);

      repository.saveAndFlush(renda);

      return mapper.mapearParaResponse(renda);
   }

   @Transactional
   public void excluirRendaPorId(UUID idRenda, JWTUserData userData) {
      Renda renda = repository.findByIdRendaAndIdUser(idRenda, userData.idUsuario())
         .orElseThrow(() -> new EntidadeNaoEncontradaException("Renda não encontrada."));

      repository.delete(renda);
   }

   private RendaResponseDTO dividirRenda(Renda atual, RendaUpdateDTO dto, LocalDate vigencia, JWTUserData userData) {
      if (atual.getMesFim() != null && vigencia.isAfter(atual.getMesFim())) {
         throw new ValorInvalidoException("O mês de vigência está fora do período da renda.");
      }

      Renda nova = new Renda(
         userData.idUsuario(),
         dto.nome(),
         dto.descricao(),
         dto.valorLiquido(),
         vigencia,
         mapper.primeiroDiaDoMes(dto.mesFim())
      );
      validarMesFim(nova);

      atual.setMesFim(vigencia.minusMonths(1));
      repository.save(atual);

      return mapper.mapearParaResponse(repository.saveAndFlush(nova));
   }

   private void validarMesFim(Renda renda) {
      if (renda.getMesFim() != null && renda.getMesFim().isBefore(renda.getMesReferencia())) {
         throw new ValorInvalidoException("O mês final não pode ser antes do mês inicial.");
      }
   }

}
