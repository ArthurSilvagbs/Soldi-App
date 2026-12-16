package com.github.ArthurSilvagbs.SoldiAPI.fatura;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FaturaRepository extends JpaRepository<Fatura, UUID> {

   @Query("SELECT f FROM Fatura f WHERE f.idFatura = :idFatura AND f.idUser = :idUser")
   Optional<Fatura> findByIdFaturaAndIdUser(@Param("idFatura") UUID idFatura, @Param("idUser") UUID idUser);

   @Lock(LockModeType.PESSIMISTIC_WRITE)
   @Query("SELECT f FROM Fatura f WHERE f.idFatura = :idFatura AND f.idUser = :idUser")
   Optional<Fatura> findByIdFaturaAndIdUserComTrava(@Param("idFatura") UUID idFatura, @Param("idUser") UUID idUser);

   @Query("""
      SELECT f FROM Fatura f
      WHERE f.idCartao = :idCartao AND f.idUser = :idUser
      ORDER BY f.dataVencimento
      """)
   List<Fatura> findByIdCartaoAndIdUser(@Param("idCartao") UUID idCartao, @Param("idUser") UUID idUser);

   @Query("""
      SELECT f FROM Fatura f
      WHERE f.idCartao = :idCartao AND f.dataVencimento >= :inicio AND f.dataVencimento < :fim
      """)
   Optional<Fatura> findByIdCartaoNoPeriodo(
      @Param("idCartao") UUID idCartao,
      @Param("inicio") LocalDate inicio,
      @Param("fim") LocalDate fim
   );
}
