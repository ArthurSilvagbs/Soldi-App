package com.github.ArthurSilvagbs.SoldiAPI.fatura;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface ItemFaturaRepository extends JpaRepository<ItemFatura, UUID> {

   @Query("SELECT i FROM ItemFatura i WHERE i.idFatura IN :idsFatura ORDER BY i.dataCompra, i.createdAt")
   List<ItemFatura> findByIdsFatura(@Param("idsFatura") List<UUID> idsFatura);

   @Query("SELECT i FROM ItemFatura i WHERE i.idCompra = :idCompra AND i.idUser = :idUser")
   List<ItemFatura> findByIdCompraAndIdUser(@Param("idCompra") UUID idCompra, @Param("idUser") UUID idUser);

   @Query("""
      SELECT COALESCE(SUM(i.valor), 0)
      FROM ItemFatura i
      JOIN Fatura f ON f.idFatura = i.idFatura
      WHERE f.idCartao = :idCartao AND f.paga = false
      """)
   BigDecimal sumValorEmAbertoByIdCartao(@Param("idCartao") UUID idCartao);
}
