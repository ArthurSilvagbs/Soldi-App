package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import com.github.ArthurSilvagbs.SoldiAPI.IntegrationTestBase;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RendaCLTIntegrationTest extends IntegrationTestBase {

    private static final String CONTRACHEQUE = """
            {"nome":"Salario","descricao":"Setembro","mesReferencia":"2026-09-30","mesFim":"2026-09-30","salarioBruto":2000.00,
             "bonus":200.00,"valeRefeicaoDia":33.85,"valeTransporteDia":22.00,"outraAjudaDeCusto":300.00}
            """;

    private String soComSalario(String salario) {
        return """
                {"nome":"Salario","descricao":"CLT","mesReferencia":"2026-09-01","salarioBruto":%s}
                """.formatted(salario);
    }

    private String criar(String auth, String body) throws Exception {
        String resposta = mvc.perform(post("/renda/clt")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.idRenda");
    }

    @Test
    void deveBaterComOContracheque() throws Exception {
        String auth = autenticar("arthur@email.com");
        String id = criar(auth, CONTRACHEQUE);

        mvc.perform(get("/renda/clt/id-renda/" + id).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inss").value(173.68))
                .andExpect(jsonPath("$.irrf").value(0.0))
                .andExpect(jsonPath("$.descontoValeTransporte").value(120.00))
                .andExpect(jsonPath("$.valorLiquido").value(3379.17))
                .andExpect(jsonPath("$.mesReferencia").value("2026-09-01"))
                .andExpect(jsonPath("$.diasUteis").value(21))
                .andExpect(jsonPath("$.valeRefeicaoNoMes").value(710.85))
                .andExpect(jsonPath("$.valeTransporteNoMes").value(462.00));

        mvc.perform(get("/renda").header("Authorization", auth))
                .andExpect(jsonPath("$.content[0].valorLiquido").value(3379.17))
                .andExpect(jsonPath("$.content[0].tipo").value("CLT"));
    }

    @Test
    void deveRecalcularAoEditarEExcluirPelaRotaDeRenda() throws Exception {
        String auth = autenticar("arthur@email.com");
        String id = criar(auth, soComSalario("5000.00"));

        mvc.perform(put("/renda/clt/id-renda/" + id)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(soComSalario("6000.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inss").value(641.51))
                .andExpect(jsonPath("$.irrf").value(385.10))
                .andExpect(jsonPath("$.valorLiquido").value(4973.39));

        mvc.perform(delete("/renda/id-renda/" + id).header("Authorization", auth))
                .andExpect(status().isNoContent());

        mvc.perform(get("/renda/clt/id-renda/" + id).header("Authorization", auth))
                .andExpect(status().isNotFound());
    }

    private static final String VALES = """
            {"nome":"Salario","descricao":"CLT","mesReferencia":"2026-09-01","mesFim":"2026-11-01","salarioBruto":2000.00,
             "bonus":200.00,"valeRefeicaoDia":33.85,"valeTransporteDia":22.00,"outraAjudaDeCusto":300.00}
            """;

    private ResultActions ajustar(String auth, String id, String mes, String body) throws Exception {
        return mvc.perform(put("/renda/clt/id-renda/" + id + "/ajustes/" + mes)
                .header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void ajusteValeSoNoMesEscolhidoEPodeSerDesfeito() throws Exception {
        String auth = autenticar("arthur@email.com");
        String id = criar(auth, VALES);

        ajustar(auth, id, "2026-10-01", "{\"valeRefeicao\":0}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valeRefeicaoNoMes").value(0.0))
                .andExpect(jsonPath("$.ajusteValeRefeicao").value(0.0))
                .andExpect(jsonPath("$.valeRefeicaoAutomatico").value(710.85))
                .andExpect(jsonPath("$.valeTransporteNoMes").value(462.00))
                .andExpect(jsonPath("$.valorLiquido").value(2668.32));

        mvc.perform(get("/renda/clt/id-renda/" + id + "?mes=2026-09-01").header("Authorization", auth))
                .andExpect(jsonPath("$.valorLiquido").value(3379.17));

        ajustar(auth, id, "2026-10-01", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorLiquido").value(3379.17));
    }

    private static final String AUMENTO_EM_OUTUBRO = """
            {"nome":"Salario","descricao":"CLT","mesReferencia":"2026-09-01","mesFim":"2026-11-01","aplicarAPartirDe":"2026-10-01",
             "salarioBruto":2500.00,"bonus":200.00,"valeRefeicaoDia":33.85,"valeTransporteDia":22.00,"outraAjudaDeCusto":300.00}
            """;

    private ResultActions editar(String auth, String id, String body) throws Exception {
        return mvc.perform(put("/renda/clt/id-renda/" + id)
                .header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void alteracaoAPartirDeUmMesPreservaOPassadoELevaOsAjustes() throws Exception {
        String auth = autenticar("arthur@email.com");
        String id = criar(auth, VALES);
        ajustar(auth, id, "2026-11-01", "{\"valeRefeicao\":0}").andExpect(status().isOk());

        String resposta = editar(auth, id, AUMENTO_EM_OUTUBRO)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mesReferencia").value("2026-10-01"))
                .andExpect(jsonPath("$.mesFim").value("2026-11-01"))
                .andExpect(jsonPath("$.salarioBruto").value(2500.00))
                .andReturn().getResponse().getContentAsString();
        String idNova = JsonPath.read(resposta, "$.idRenda");

        mvc.perform(get("/renda/clt/id-renda/" + id + "?mes=2026-09-01").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mesFim").value("2026-09-01"))
                .andExpect(jsonPath("$.salarioBruto").value(2000.00))
                .andExpect(jsonPath("$.valorLiquido").value(3379.17));
        mvc.perform(get("/renda/clt/id-renda/" + id + "?mes=2026-11-01").header("Authorization", auth))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/renda/clt/id-renda/" + idNova + "?mes=2026-11-01").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ajusteValeRefeicao").value(0.0));
    }

    @Test
    void alteracaoAPartirDeMesForaDoPeriodoDeveSerRecusada() throws Exception {
        String auth = autenticar("arthur@email.com");
        String id = criar(auth, VALES);

        editar(auth, id, AUMENTO_EM_OUTUBRO.replace("2026-10-01", "2027-01-01")).andExpect(status().isBadRequest());
    }

    @Test
    void naoDeveAjustarMesForaDoPeriodoNemDeOutroUsuario() throws Exception {
        String auth = autenticar("arthur@email.com");
        String id = criar(auth, VALES);

        ajustar(auth, id, "2026-12-01", "{\"valeRefeicao\":10}").andExpect(status().isBadRequest());
        ajustar(autenticar("outro@email.com"), id, "2026-10-01", "{\"valeRefeicao\":10}").andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirRendaQueTemAjuste() throws Exception {
        String auth = autenticar("arthur@email.com");
        String id = criar(auth, VALES);
        ajustar(auth, id, "2026-10-01", "{\"valeTransporte\":100}").andExpect(status().isOk());

        mvc.perform(delete("/renda/id-renda/" + id).header("Authorization", auth))
                .andExpect(status().isNoContent());
    }

    @Test
    void naoDeveEditarCltPelaRotaDeRendaGenerica() throws Exception {
        String auth = autenticar("arthur@email.com");
        String id = criar(auth, soComSalario("3000.00"));

        mvc.perform(put("/renda/id-renda/" + id)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"X","descricao":"X","valorLiquido":1,"mesReferencia":"2026-09-01"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRecusarDescontoMaiorQueORecebido() throws Exception {
        mvc.perform(post("/renda/clt")
                        .header("Authorization", autenticar("arthur@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"X","descricao":"X","mesReferencia":"2026-09-01","salarioBruto":100,"outrosDescontos":500}
                                """))
                .andExpect(status().isBadRequest());
    }
}
