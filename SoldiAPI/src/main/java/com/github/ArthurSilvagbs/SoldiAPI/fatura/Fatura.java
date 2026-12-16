package com.github.ArthurSilvagbs.SoldiAPI.fatura;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "fatura")
@Getter
@NoArgsConstructor
public class Fatura {

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID idFatura;

   @Column(name = "id_user", nullable = false, updatable = false)
   private UUID idUser;

   @Column(name = "id_cartao", nullable = false, updatable = false)
   private UUID idCartao;

   @Column(name = "data_vencimento", nullable = false)
   private LocalDate dataVencimento;

   @Column(name = "paga", nullable = false)
   private boolean paga;

   @Column(name = "data_pagamento")
   private LocalDate dataPagamento;

   @CreationTimestamp
   @Column(name = "created_at", updatable = false)
   private LocalDateTime createdAt;

   @UpdateTimestamp
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   public Fatura(
      UUID idUser,
      UUID idCartao,
      LocalDate dataVencimento
   ) {
      this.idUser = idUser;
      this.idCartao = idCartao;
      this.dataVencimento = dataVencimento;
      this.paga = false;
   }

   public void pagar(LocalDate dataPagamento) {
      this.paga = true;
      this.dataPagamento = dataPagamento;
   }
}
