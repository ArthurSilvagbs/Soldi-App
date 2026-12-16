package com.github.ArthurSilvagbs.SoldiAPI.fatura;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "item_fatura")
@Getter
@NoArgsConstructor
public class ItemFatura {

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID idItemFatura;

   @Column(name = "id_user", nullable = false, updatable = false)
   private UUID idUser;

   @Column(name = "id_fatura", nullable = false, updatable = false)
   private UUID idFatura;

   @Column(name = "id_compra", nullable = false, updatable = false)
   private UUID idCompra;

   @Column(name = "id_categoria", nullable = false)
   private UUID idCategoria;

   @Column(name = "descricao", nullable = false)
   private String descricao;

   @Column(name = "valor", nullable = false, precision = 19, scale = 2)
   private BigDecimal valor;

   @Column(name = "data_compra", nullable = false)
   private LocalDate dataCompra;

   @Column(name = "numero_parcela", nullable = false)
   private Integer numeroParcela;

   @Column(name = "total_parcelas", nullable = false)
   private Integer totalParcelas;

   @Column(name = "assinatura", nullable = false, updatable = false)
   private boolean assinatura;

   @CreationTimestamp
   @Column(name = "created_at", updatable = false)
   private LocalDateTime createdAt;

   @UpdateTimestamp
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   public ItemFatura(
      UUID idUser,
      UUID idFatura,
      UUID idCompra,
      UUID idCategoria,
      String descricao,
      BigDecimal valor,
      LocalDate dataCompra,
      Integer numeroParcela,
      Integer totalParcelas,
      boolean assinatura
   ) {
      this.idUser = idUser;
      this.idFatura = idFatura;
      this.idCompra = idCompra;
      this.idCategoria = idCategoria;
      this.descricao = descricao;
      this.valor = valor;
      this.dataCompra = dataCompra;
      this.numeroParcela = numeroParcela;
      this.totalParcelas = totalParcelas;
      this.assinatura = assinatura;
   }
}
