package com.github.ArthurSilvagbs.SoldiAPI.renda;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "renda")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Inheritance(strategy = InheritanceType.JOINED)
public class Renda {

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID idRenda;

   @Column(name = "id_user", nullable = false)
   private UUID idUser;

   @Setter
   @Column(name = "nome", nullable = false, length = 50)
   private String nome;

   @Setter
   @Column(name = "descricao")
   private String descricao;

   @Setter
   @Column(name = "valor_liquido", precision = 19, scale = 2, nullable = false)
   private BigDecimal valorLiquido;

   @Setter
   @Column(name = "mes_referencia", nullable = false)
   private LocalDate mesReferencia;

   @CreationTimestamp
   @Column(name = "created_at", updatable = false)
   private LocalDateTime createdAt;

   @UpdateTimestamp
   @Column(name = "updated_at")
   private LocalDateTime updatedAt;

    public Renda(
            UUID idUser,
            String nome,
            String descricao,
            BigDecimal valorLiquido,
            LocalDate mesReferencia
    ) {
        this.idUser = idUser;
        this.nome = nome;
        this.descricao = descricao;
        this.valorLiquido = valorLiquido;
        this.mesReferencia = mesReferencia;
    }

}
