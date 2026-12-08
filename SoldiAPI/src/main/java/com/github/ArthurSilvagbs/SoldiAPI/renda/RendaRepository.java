package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.renda.dto.RendaTotalPorMesDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RendaRepository extends JpaRepository<Renda, UUID> {

   @Query("SELECT r FROM Renda r WHERE r.idRenda = :idRenda AND r.idUser = :idUser")
   Optional<Renda> findByIdRendaAndIdUser(@Param("idRenda") UUID idRenda, @Param("idUser") UUID idUser);

   @Query("SELECT r FROM Renda r WHERE r.idUser = :idUser ORDER BY r.valorLiquido DESC")
   Page<Renda> findByIdUser(@Param("idUser") UUID idUser, Pageable pg);

   @Query("""
      SELECT COALESCE(SUM(r.valorLiquido), 0) FROM Renda r
      WHERE r.mesReferencia >= :inicio
        AND r.mesReferencia < :fim
        AND r.idUser = :idUser
      """)
   BigDecimal sumRendaMesAtualByIdUser(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim, @Param("idUser") UUID idUser);

   @Query("""
      SELECT EXTRACT(MONTH FROM r.mesReferencia), SUM(r.valorLiquido)
      FROM Renda r
      WHERE r.idUser = :idUser AND r.mesReferencia >= :inicio AND r.mesReferencia < :fim
      GROUP BY EXTRACT(MONTH FROM r.mesReferencia)
      """)
   List<RendaTotalPorMesDTO> totalPorMesNoPeriodo(
      @Param("inicio") LocalDate inicio,
      @Param("fim") LocalDate fim,
      @Param("idUser") UUID idUser
   );

}
