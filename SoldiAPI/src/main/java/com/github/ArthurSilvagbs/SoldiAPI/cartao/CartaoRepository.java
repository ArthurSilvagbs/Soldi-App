package com.github.ArthurSilvagbs.SoldiAPI.cartao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartaoRepository extends JpaRepository<Cartao, UUID> {

   @Query("SELECT c FROM Cartao c WHERE c.idCartao = :idCartao AND c.idUser = :idUser")
   Optional<Cartao> findByIdCartaoAndIdUser(@Param("idCartao") UUID idCartao, @Param("idUser") UUID idUser);

   @Query("SELECT c FROM Cartao c WHERE c.idUser = :idUser ORDER BY c.nome")
   List<Cartao> findByIdUser(@Param("idUser") UUID idUser);
}
