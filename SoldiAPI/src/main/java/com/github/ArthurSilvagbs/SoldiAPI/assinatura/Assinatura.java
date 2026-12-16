package com.github.ArthurSilvagbs.SoldiAPI.assinatura;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.UUID;

@Entity
@Table(name = "assinatura")
@Getter
@NoArgsConstructor
public class Assinatura {

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID idAssinatura;

   @Column(name = "id_user", nullable = false, updatable = false)
   private UUID idUser;

   @Column(name = "id_cartao", nullable = false, updatable = false)
   private UUID idCartao;

   @Column(name = "id_categoria", nullable = false)
   private UUID idCategoria;

   @Column(name = "descricao", nullable = false)
   private String descricao;

   @Column(name = "valor", nullable = false, precision = 19, scale = 2)
   private BigDecimal valor;

   @Column(name = "dia_cobranca", nullable = false)
   private Integer diaCobranca;

   @Column(name = "proxima_cobranca", nullable = false)
   private LocalDate proximaCobranca;

   @CreationTimestamp
   @Column(name = "created_at", updatable = false)
   private LocalDateTime createdAt;

   @UpdateTimestamp
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   public Assinatura(
      UUID idUser,
      UUID idCartao,
      UUID idCategoria,
      String descricao,
      BigDecimal valor,
      Integer diaCobranca,
      LocalDate proximaCobranca
   ) {
      this.idUser = idUser;
      this.idCartao = idCartao;
      this.idCategoria = idCategoria;
      this.descricao = descricao;
      this.valor = valor;
      this.diaCobranca = diaCobranca;
      this.proximaCobranca = proximaCobranca;
   }

   public void avancarCobranca() {
      YearMonth proximoMes = YearMonth.from(proximaCobranca).plusMonths(1);
      this.proximaCobranca = proximoMes.atDay(Math.min(diaCobranca, proximoMes.lengthOfMonth()));
   }
}
