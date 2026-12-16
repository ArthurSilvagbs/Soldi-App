package com.github.ArthurSilvagbs.SoldiAPI.assinatura;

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
public interface AssinaturaRepository extends JpaRepository<Assinatura, UUID> {

   @Query("SELECT a FROM Assinatura a WHERE a.idAssinatura = :idAssinatura AND a.idUser = :idUser")
   Optional<Assinatura> findByIdAssinaturaAndIdUser(@Param("idAssinatura") UUID idAssinatura, @Param("idUser") UUID idUser);

   @Query("""
      SELECT a FROM Assinatura a
      WHERE a.idCartao = :idCartao AND a.idUser = :idUser
      ORDER BY a.descricao
      """)
   List<Assinatura> findByIdCartaoAndIdUser(@Param("idCartao") UUID idCartao, @Param("idUser") UUID idUser);

   @Lock(LockModeType.PESSIMISTIC_WRITE)
   @Query("""
      SELECT a FROM Assinatura a
      WHERE a.idCartao = :idCartao AND a.idUser = :idUser AND a.proximaCobranca <= :hoje
      ORDER BY a.idAssinatura
      """)
   List<Assinatura> findPendentesComTrava(
      @Param("idCartao") UUID idCartao,
      @Param("idUser") UUID idUser,
      @Param("hoje") LocalDate hoje
   );
}
