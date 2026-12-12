package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import com.github.ArthurSilvagbs.SoldiAPI.exceptions.EntidadeNaoEncontradaException;
import com.github.ArthurSilvagbs.SoldiAPI.exceptions.ValorInvalidoException;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTCreateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.renda.clt.dto.RendaCLTUpdateDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.JWTUserData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

        return mapper.mapearParaResponse(repository.saveAndFlush(renda));
    }

    @Transactional(readOnly = true)
    public RendaCLTResponseDTO buscarRendaPorId(UUID id, JWTUserData userData) {
        return mapper.mapearParaResponse(buscar(id, userData));
    }

    @Transactional
    public RendaCLTResponseDTO editarRenda(RendaCLTUpdateDTO dto, UUID id, JWTUserData userData) {
        RendaCLT renda = buscar(id, userData);

        renda.setNome(dto.nome());
        renda.setDescricao(dto.descricao());
        renda.setMesReferencia(dto.mesReferencia().withDayOfMonth(1));
        renda.setSalarioBruto(dto.salarioBruto());
        renda.setBonus(mapper.zeroSeNulo(dto.bonus()));
        renda.setValeRefeicao(mapper.zeroSeNulo(dto.valeRefeicao()));
        renda.setValeTransporte(mapper.zeroSeNulo(dto.valeTransporte()));
        renda.setOutraAjudaDeCusto(mapper.zeroSeNulo(dto.outraAjudaDeCusto()));
        renda.setOutrosDescontos(mapper.zeroSeNulo(dto.outrosDescontos()));
        calcularDescontosELiquido(renda);

        return mapper.mapearParaResponse(repository.saveAndFlush(renda));
    }

    private RendaCLT buscar(UUID id, JWTUserData userData) {
        return repository.findByIdRendaAndIdUser(id, userData.idUsuario())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Renda não encontrada."));
    }

    private void calcularDescontosELiquido(RendaCLT renda) {
        // INSS e IRRF incidem sobre salário e bônus. Vales e ajuda de custo ficam de fora.
        BigDecimal salarioTributavel = renda.getSalarioBruto().add(renda.getBonus());
        BigDecimal inss = calcularInss(salarioTributavel);

        renda.setInss(inss);
        renda.setIrrf(calcularIrrf(salarioTributavel, inss));
        renda.setDescontoValeTransporte(calcularDescontoValeTransporte(renda.getSalarioBruto(), renda.getValeTransporte()));

        BigDecimal proventos = salarioTributavel
                .add(renda.getValeRefeicao())
                .add(renda.getValeTransporte())
                .add(renda.getOutraAjudaDeCusto());
        BigDecimal descontos = renda.getInss()
                .add(renda.getIrrf())
                .add(renda.getDescontoValeTransporte())
                .add(renda.getOutrosDescontos());
        BigDecimal liquido = proventos.subtract(descontos);

        if (liquido.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValorInvalidoException("Os descontos não podem ser maiores que os valores recebidos.");
        }

        renda.setValorLiquido(liquido);
    }

    /** Progressivo: cada alíquota vale só para o pedaço do salário que cai na faixa dela. */
    private BigDecimal calcularInss(BigDecimal salario) {
        BigDecimal total = parteDaFaixa(salario, "0", "1621.00", "0.075")
                .add(parteDaFaixa(salario, "1621.00", "2902.84", "0.09"))
                .add(parteDaFaixa(salario, "2902.84", "4354.27", "0.12"))
                .add(parteDaFaixa(salario, "4354.27", "8475.55", "0.14"));

        // Corta os centavos que sobram, como na folha de pagamento.
        return total.setScale(2, RoundingMode.DOWN);
    }

    private BigDecimal parteDaFaixa(BigDecimal salario, String inicio, String fim, String aliquota) {
        BigDecimal dentroDaFaixa = salario.min(valor(fim)).subtract(valor(inicio)).max(BigDecimal.ZERO);
        return dentroDaFaixa.multiply(valor(aliquota));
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

    /** A empresa desconta até 6% do salário, sem passar do valor do próprio vale. */
    private BigDecimal calcularDescontoValeTransporte(BigDecimal salarioBruto, BigDecimal valeTransporte) {
        BigDecimal limite = salarioBruto.multiply(valor("0.06")).setScale(2, RoundingMode.DOWN);
        return limite.min(valeTransporte);
    }

    private BigDecimal valor(String numero) {
        return new BigDecimal(numero);
    }
}
