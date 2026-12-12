package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import com.github.ArthurSilvagbs.SoldiAPI.IntegrationTestBase;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RendaCLTIntegrationTest extends IntegrationTestBase {

    private static final String CONTRACHEQUE = """
            {"nome":"Salario","descricao":"Setembro","mesReferencia":"2026-09-30","salarioBruto":2000.00,
             "bonus":200.00,"valeRefeicao":710.85,"valeTransporte":462.00,"outraAjudaDeCusto":300.00}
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
                .andExpect(jsonPath("$.mesReferencia").value("2026-09-01"));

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
