package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTResponseDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class RendaCLTMapper {

    public RendaCLT mapearParaRenda(UUID idUser, RendaCLTCreateDTO dto) {
        return new RendaCLT(
                idUser,
                dto.nome(),
                dto.descricao(),
                dto.mesReferencia().withDayOfMonth(1),
                dto.salarioBruto(),
                zeroSeNulo(dto.bonus()),
                zeroSeNulo(dto.valeRefeicao()),
                zeroSeNulo(dto.valeTransporte()),
                zeroSeNulo(dto.outraAjudaDeCusto()),
                zeroSeNulo(dto.outrosDescontos())
        );
    }

    public RendaCLTResponseDTO mapearParaResponse(RendaCLT renda) {
        return new RendaCLTResponseDTO(
                renda.getIdRenda(),
                renda.getNome(),
                renda.getDescricao(),
                renda.getMesReferencia(),
                renda.getSalarioBruto(),
                renda.getBonus(),
                renda.getValeRefeicao(),
                renda.getValeTransporte(),
                renda.getOutraAjudaDeCusto(),
                renda.getInss(),
                renda.getIrrf(),
                renda.getDescontoValeTransporte(),
                renda.getOutrosDescontos(),
                renda.getValorLiquido(),
                renda.getCreatedAt()
        );
    }

    public BigDecimal zeroSeNulo(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
