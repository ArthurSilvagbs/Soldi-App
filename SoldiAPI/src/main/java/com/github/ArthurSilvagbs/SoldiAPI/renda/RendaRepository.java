package com.github.ArthurSilvagbs.SoldiAPI.renda;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
      SELECT r FROM Renda r
      WHERE r.idUser = :idUser
        AND r.mesReferencia <= :mes
        AND (r.mesFim IS NULL OR r.mesFim >= :mes)
      """)
   List<Renda> findAtivasNoMes(@Param("mes") LocalDate mes, @Param("idUser") UUID idUser);

}
