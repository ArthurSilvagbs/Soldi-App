package com.github.ArthurSilvagbs.SoldiAPI.cartao;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "cartao")
@Getter
@NoArgsConstructor
public class Cartao {

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID idCartao;

   @Column(name = "id_user", nullable = false, updatable = false)
   private UUID idUser;

   @Setter
   @Column(name = "nome", nullable = false, length = 50)
   private String nome;

   @Setter
   @Column(name = "limite", nullable = false, precision = 19, scale = 2)
   private BigDecimal limite;

   @Setter
   @Column(name = "dia_fechamento", nullable = false)
   private Integer diaFechamento;

   @Setter
   @Column(name = "dia_vencimento", nullable = false)
   private Integer diaVencimento;

   @Setter
   @Column(name = "cor", nullable = false, length = 7)
   private String cor;

   @CreationTimestamp
   @Column(name = "created_at", updatable = false)
   private LocalDateTime createdAt;

   @UpdateTimestamp
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

   public Cartao(
      UUID idUser,
      String nome,
      BigDecimal limite,
      Integer diaFechamento,
      Integer diaVencimento,
      String cor
   ) {
      this.idUser = idUser;
      this.nome = nome;
      this.limite = limite;
      this.diaFechamento = diaFechamento;
      this.diaVencimento = diaVencimento;
      this.cor = cor;
   }
}
