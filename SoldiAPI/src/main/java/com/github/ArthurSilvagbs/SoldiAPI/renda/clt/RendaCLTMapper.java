package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTResponseDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import com.github.ArthurSilvagbs.SoldiAPI.renda.DiasUteis;
import java.util.UUID;

@Component
public class RendaCLTMapper {

    public RendaCLT mapearParaRenda(UUID idUser, RendaCLTCreateDTO dto) {
        return new RendaCLT(
                idUser,
                dto.nome(),
                dto.descricao(),
                dto.mesReferencia().withDayOfMonth(1),
                primeiroDiaDoMes(dto.mesFim()),
                dto.salarioBruto(),
                zeroSeNulo(dto.bonus()),
                zeroSeNulo(dto.valeRefeicaoDia()),
                zeroSeNulo(dto.valeTransporteDia()),
                zeroSeNulo(dto.outraAjudaDeCusto()),
                zeroSeNulo(dto.outrosDescontos())
        );
    }

    public RendaCLTResponseDTO mapearParaResponse(RendaCLT renda) {
        return mapearParaResponse(renda, renda.mesDeCalculo(YearMonth.now()));
    }

    public RendaCLTResponseDTO mapearParaResponse(RendaCLT renda, YearMonth mes) {
        AjusteVales ajuste = renda.ajusteDoMes(mes);

        return new RendaCLTResponseDTO(
                renda.getIdRenda(),
                renda.getNome(),
                renda.getDescricao(),
                renda.getMesReferencia(),
                renda.getMesFim(),
                renda.getSalarioBruto(),
                renda.getBonus(),
                renda.getValeRefeicaoDia(),
                renda.getValeTransporteDia(),
                renda.getOutraAjudaDeCusto(),
                renda.getInss(),
                renda.getIrrf(),
                renda.descontoValeTransporteDoMes(mes),
                renda.getOutrosDescontos(),
                renda.liquidoDoMes(mes),
                mes.atDay(1),
                DiasUteis.contar(mes),
                renda.valeRefeicaoDoMes(mes),
                renda.valeTransporteDoMes(mes),
                renda.valeRefeicaoAutomatico(mes),
                renda.valeTransporteAutomatico(mes),
                ajuste == null ? null : ajuste.valeRefeicao(),
                ajuste == null ? null : ajuste.valeTransporte(),
                renda.getCreatedAt()
        );
    }

    public LocalDate primeiroDiaDoMes(LocalDate data) {
        return data == null ? null : data.withDayOfMonth(1);
    }

    public BigDecimal zeroSeNulo(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
