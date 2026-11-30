package com.github.ArthurSilvagbs.SoldiAPI.renda;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "renda")
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Renda {

    private UUID idRenda;
    private UUID idUser;
    private String descricao;
    private BigDecimal valorLiquido;
    private LocalDate mesReferencia;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Renda(
            UUID idUser,
            String descricao,
            BigDecimal valorLiquido,
            LocalDate mesReferencia
    ) {
        this.idUser = idUser;
        this.descricao = descricao;
        this.valorLiquido = valorLiquido;
        this.mesReferencia = mesReferencia;
    }

}
