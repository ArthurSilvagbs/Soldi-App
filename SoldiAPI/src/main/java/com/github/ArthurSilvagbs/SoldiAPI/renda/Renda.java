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
import java.time.YearMonth;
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

   @Setter
   @Column(name = "mes_fim")
   private LocalDate mesFim;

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
            LocalDate mesReferencia,
            LocalDate mesFim
    ) {
        this.idUser = idUser;
        this.nome = nome;
        this.descricao = descricao;
        this.valorLiquido = valorLiquido;
        this.mesReferencia = mesReferencia;
        this.mesFim = mesFim;
    }

    public BigDecimal liquidoDoMes(YearMonth mes) {
        return valorLiquido;
    }

    public YearMonth mesDeCalculo(YearMonth atual) {
        YearMonth inicio = YearMonth.from(mesReferencia);
        if (atual.isBefore(inicio)) {
            return inicio;
        }
        if (mesFim != null && atual.isAfter(YearMonth.from(mesFim))) {
            return YearMonth.from(mesFim);
        }
        return atual;
    }

}
