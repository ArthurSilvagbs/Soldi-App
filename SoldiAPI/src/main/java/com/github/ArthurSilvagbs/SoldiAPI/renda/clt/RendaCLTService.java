package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.AjusteValesDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTUpdateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Os descontos usam os valores de 2026. As tabelas mudam: revisar todo ano.
 * INSS: Portaria Interministerial MPS/MF nº 13/2026. IRRF: tabela mensal e redução da Lei 15.270/2025.
 */
@Service
@RequiredArgsConstructor
public class RendaCLTService {

    private final RendaCLTRepository repository;
    private final RendaCLTMapper mapper;

    @Transactional
    public RendaCLTResponseDTO registrarRenda(RendaCLTCreateDTO dto, JWTUserData userData) {
        RendaCLT renda = mapper.mapearParaRenda(userData.idUsuario(), dto);
        calcularDescontosELiquido(renda);
        validarMesFim(renda);

        return mapper.mapearParaResponse(repository.saveAndFlush(renda));
    }

    @Transactional(readOnly = true)
    public RendaCLTResponseDTO buscarRendaPorId(UUID id, LocalDate mes, JWTUserData userData) {
        RendaCLT renda = buscar(id, userData);
        if (mes == null) {
            return mapper.mapearParaResponse(renda);
        }
        return mapper.mapearParaResponse(renda, mesDaRenda(renda, mes));
    }

    @Transactional
    public RendaCLTResponseDTO ajustarVales(UUID id, LocalDate mes, AjusteValesDTO dto, JWTUserData userData) {
        RendaCLT renda = buscar(id, userData);
        YearMonth mesAjustado = mesDaRenda(renda, mes);

        renda.ajustarVales(mesAjustado, dto.valeRefeicao(), dto.valeTransporte());
        if (renda.liquidoDoMes(mesAjustado).compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValorInvalidoException("Os descontos não podem ser maiores que os valores recebidos.");
        }

        return mapper.mapearParaResponse(repository.saveAndFlush(renda), mesAjustado);
    }

    private YearMonth mesDaRenda(RendaCLT renda, LocalDate data) {
        YearMonth mes = YearMonth.from(data);
        if (!renda.mesDeCalculo(mes).equals(mes)) {
            throw new ValorInvalidoException("O mês está fora do período da renda.");
        }
        return mes;
    }

    @Transactional
    public RendaCLTResponseDTO editarRenda(RendaCLTUpdateDTO dto, UUID id, JWTUserData userData) {
        RendaCLT renda = buscar(id, userData);

        LocalDate vigencia = mapper.primeiroDiaDoMes(dto.aplicarAPartirDe());
        if (vigencia != null && vigencia.isAfter(renda.getMesReferencia())) {
            return dividirRenda(renda, dto, vigencia, userData);
        }

        renda.setNome(dto.nome());
        renda.setDescricao(dto.descricao());
        renda.setMesReferencia(dto.mesReferencia().withDayOfMonth(1));
        renda.setMesFim(mapper.primeiroDiaDoMes(dto.mesFim()));
        validarMesFim(renda);
        renda.setSalarioBruto(dto.salarioBruto());
        renda.setBonus(mapper.zeroSeNulo(dto.bonus()));
        renda.setValeRefeicaoDia(mapper.zeroSeNulo(dto.valeRefeicaoDia()));
        renda.setValeTransporteDia(mapper.zeroSeNulo(dto.valeTransporteDia()));
        renda.setOutraAjudaDeCusto(mapper.zeroSeNulo(dto.outraAjudaDeCusto()));
        renda.setOutrosDescontos(mapper.zeroSeNulo(dto.outrosDescontos()));
        calcularDescontosELiquido(renda);

        return mapper.mapearParaResponse(repository.saveAndFlush(renda));
    }

    private RendaCLTResponseDTO dividirRenda(RendaCLT atual, RendaCLTUpdateDTO dto, LocalDate vigencia, JWTUserData userData) {
        if (atual.getMesFim() != null && vigencia.isAfter(atual.getMesFim())) {
            throw new ValorInvalidoException("O mês de vigência está fora do período da renda.");
        }

        RendaCLT nova = mapper.mapearParaRenda(userData.idUsuario(), new RendaCLTCreateDTO(
                dto.nome(),
                dto.descricao(),
                vigencia,
                dto.mesFim(),
                dto.salarioBruto(),
                dto.bonus(),
                dto.valeRefeicaoDia(),
                dto.valeTransporteDia(),
                dto.outraAjudaDeCusto(),
                dto.outrosDescontos()
        ));
        validarMesFim(nova);
        levarAjustes(atual, nova, vigencia);
        calcularDescontosELiquido(nova);

        atual.setMesFim(vigencia.minusMonths(1));
        repository.save(atual);

        return mapper.mapearParaResponse(repository.saveAndFlush(nova));
    }

    private void levarAjustes(RendaCLT atual, RendaCLT nova, LocalDate vigencia) {
        for (Map.Entry<LocalDate, AjusteVales> ajuste : new HashMap<>(atual.getAjustes()).entrySet()) {
            if (!ajuste.getKey().isBefore(vigencia)) {
                nova.getAjustes().put(ajuste.getKey(), ajuste.getValue());
                atual.getAjustes().remove(ajuste.getKey());
            }
        }
    }

    private RendaCLT buscar(UUID id, JWTUserData userData) {
        return repository.findByIdRendaAndIdUser(id, userData.idUsuario())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Renda não encontrada."));
    }

    private void validarMesFim(RendaCLT renda) {
        if (renda.getMesFim() != null && renda.getMesFim().isBefore(renda.getMesReferencia())) {
            throw new ValorInvalidoException("O mês final não pode ser antes do mês inicial.");
        }
    }

    private void calcularDescontosELiquido(RendaCLT renda) {
        BigDecimal salarioTributavel = renda.getSalarioBruto().add(renda.getBonus());
        BigDecimal inss = calcularInss(salarioTributavel);

        renda.setInss(inss);
        renda.setIrrf(calcularIrrf(salarioTributavel, inss));

        BigDecimal liquido = renda.liquidoDoMes(YearMonth.from(renda.getMesReferencia()));

        if (liquido.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValorInvalidoException("Os descontos não podem ser maiores que os valores recebidos.");
        }

        renda.setValorLiquido(liquido);
    }

    private BigDecimal calcularInss(BigDecimal salario) {
        BigDecimal teto = valor("8475.55");
        if (salario.compareTo(teto) > 0) {
            salario = teto;
        }

        BigDecimal total;
        if (salario.compareTo(valor("1621.00")) <= 0) {
            total = salario.multiply(valor("0.075"));
        } else if (salario.compareTo(valor("2902.84")) <= 0) {
            total = salario.multiply(valor("0.09")).subtract(valor("24.315"));
        } else if (salario.compareTo(valor("4354.27")) <= 0) {
            total = salario.multiply(valor("0.12")).subtract(valor("111.4002"));
        } else {
            total = salario.multiply(valor("0.14")).subtract(valor("198.4856"));
        }

        // Corta os centavos que sobram, como na folha de pagamento.
        return total.setScale(2, RoundingMode.DOWN);
    }

    private BigDecimal calcularIrrf(BigDecimal salario, BigDecimal inss) {
        // Vale o maior abatimento: o INSS pago ou o desconto simplificado.
        BigDecimal base = salario.subtract(inss.max(valor("607.20")));

        BigDecimal imposto;
        if (base.compareTo(valor("2428.80")) <= 0) {
            imposto = BigDecimal.ZERO;
        } else if (base.compareTo(valor("2826.65")) <= 0) {
            imposto = base.multiply(valor("0.075")).subtract(valor("182.16"));
        } else if (base.compareTo(valor("3751.05")) <= 0) {
            imposto = base.multiply(valor("0.15")).subtract(valor("394.16"));
        } else if (base.compareTo(valor("4664.68")) <= 0) {
            imposto = base.multiply(valor("0.225")).subtract(valor("675.49"));
        } else {
            imposto = base.multiply(valor("0.275")).subtract(valor("908.73"));
        }

        // Redução de 2026: zera o imposto até 5.000 de salário e diminui aos poucos até 7.350.
        BigDecimal reducao = BigDecimal.ZERO;
        if (salario.compareTo(valor("5000.00")) <= 0) {
            reducao = valor("312.89");
        } else if (salario.compareTo(valor("7350.00")) <= 0) {
            reducao = valor("978.62").subtract(salario.multiply(valor("0.133145")));
        }

        return imposto.subtract(reducao).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal valor(String numero) {
        return new BigDecimal(numero);
    }
}
