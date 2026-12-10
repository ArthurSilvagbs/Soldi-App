package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.IntegrationTestBase;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RendaIntegrationTest extends IntegrationTestBase {

   private String rendaBody(String nome, String descricao, String valor, String mes) {
      return """
         {"nome":"%s","descricao":"%s","valorLiquido":%s,"mesReferencia":"%s"}
         """.formatted(nome, descricao, valor, mes);
   }

   private String criarRenda(String auth, String nome, String valor) throws Exception {
      String body = mvc.perform(post("/renda")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(rendaBody(nome, "Descricao", valor, "2026-01-10")))
         .andExpect(status().isCreated())
         .andReturn().getResponse().getContentAsString();
      return JsonPath.read(body, "$.idRenda");
   }

   @Test
   void fluxoFeliz_criarBuscarListarEditarEExcluir() throws Exception {
      String auth = autenticar("arthur@email.com");

      String body = mvc.perform(post("/renda")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(rendaBody("Salario", "Salario liquido", "3500.50", "2026-01-15")))
         .andExpect(status().isCreated())
         .andExpect(jsonPath("$.idRenda").exists())
         .andExpect(jsonPath("$.idUser").exists())
         .andExpect(jsonPath("$.createdAt").exists())
         .andExpect(jsonPath("$.valorLiquido").value(3500.50))
         .andExpect(jsonPath("$.mesReferencia").value("2026-01-01"))
         .andReturn().getResponse().getContentAsString();
      String idRenda = JsonPath.read(body, "$.idRenda");

      mvc.perform(get("/renda/id-renda/" + idRenda).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.nome").value("Salario"))
         .andExpect(jsonPath("$.mesReferencia").value("2026-01-01"));

      mvc.perform(get("/renda").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(1));

      mvc.perform(put("/renda/id-renda/" + idRenda)
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(rendaBody("Freela", "Projeto extra", "900.00", "2026-02-20")))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.nome").value("Freela"));

      // relê do banco para confirmar que a edição foi persistida
      mvc.perform(get("/renda/id-renda/" + idRenda).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.descricao").value("Projeto extra"))
         .andExpect(jsonPath("$.valorLiquido").value(900.00))
         .andExpect(jsonPath("$.mesReferencia").value("2026-02-01"));

      mvc.perform(delete("/renda/id-renda/" + idRenda).header("Authorization", auth))
         .andExpect(status().isNoContent());

      mvc.perform(get("/renda/id-renda/" + idRenda).header("Authorization", auth))
         .andExpect(status().isNotFound());
   }

   @Test
   void listar_deveOrdenarPorValorDecrescente() throws Exception {
      String auth = autenticar("arthur@email.com");
      criarRenda(auth, "Menor", "100.00");
      criarRenda(auth, "Maior", "5000.00");
      criarRenda(auth, "Media", "900.00");

      mvc.perform(get("/renda").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content[0].nome").value("Maior"))
         .andExpect(jsonPath("$.content[1].nome").value("Media"))
         .andExpect(jsonPath("$.content[2].nome").value("Menor"));
   }

   @ParameterizedTest
   @ValueSource(strings = {"0.00", "-10.00", "150.555"})
   void criar_valorInvalido_deveRetornar400(String valor) throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(post("/renda")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(rendaBody("Salario", "Descricao", valor, "2026-01-10")))
         .andExpect(status().isBadRequest());
   }

   @ParameterizedTest
   @ValueSource(strings = {
      "{\"descricao\":\"d\",\"valorLiquido\":10.00,\"mesReferencia\":\"2026-01-10\"}",
      "{\"nome\":\"n\",\"valorLiquido\":10.00,\"mesReferencia\":\"2026-01-10\"}",
      "{\"nome\":\"n\",\"descricao\":\"d\",\"mesReferencia\":\"2026-01-10\"}",
      "{\"nome\":\"n\",\"descricao\":\"d\",\"valorLiquido\":10.00}"
   })
   void criar_campoObrigatorioAusente_deveRetornar400(String body) throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(post("/renda")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
         .andExpect(status().isBadRequest());
   }

   @Test
   void editar_nomeCom51Caracteres_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");
      String idRenda = criarRenda(auth, "Salario", "3500.00");

      mvc.perform(put("/renda/id-renda/" + idRenda)
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(rendaBody("a".repeat(51), "Descricao", "10.00", "2026-01-10")))
         .andExpect(status().isBadRequest());
   }

   @ParameterizedTest
   @ValueSource(strings = {"0.00", "-10.00", "150.555", "100000000000000000.00"})
   void editar_valorInvalido_deveRetornar400SemAlterarARenda(String valor) throws Exception {
      String auth = autenticar("arthur@email.com");
      String idRenda = criarRenda(auth, "Salario", "3500.00");

      mvc.perform(put("/renda/id-renda/" + idRenda)
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(rendaBody("Alterada", "Descricao", valor, "2026-01-10")))
         .andExpect(status().isBadRequest());

      mvc.perform(get("/renda/id-renda/" + idRenda).header("Authorization", auth))
         .andExpect(jsonPath("$.nome").value("Salario"))
         .andExpect(jsonPath("$.valorLiquido").value(3500.00));
   }

   @Test
   void criar_valorNoLimiteDoNumeric_deveGravarSemPerderPrecisao() throws Exception {
      String auth = autenticar("arthur@email.com");

      criarRenda(auth, "Limite", "99999999999999999.99");

      // lê direto do banco: como double no JSON o valor perderia precisão
      assertThat(jdbc.queryForObject("SELECT valor_liquido FROM renda", BigDecimal.class))
         .isEqualByComparingTo("99999999999999999.99");
   }

   @Test
   void criar_valorAcimaDoLimiteDoNumeric_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(post("/renda")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(rendaBody("Salario", "Descricao", "100000000000000000.00", "2026-01-10")))
         .andExpect(status().isBadRequest());
   }

   @Test
   void criar_textosNoLimiteDeTamanho_deveRetornar201() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(post("/renda")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(rendaBody("a".repeat(50), "b".repeat(255), "10.00", "2026-01-10")))
         .andExpect(status().isCreated());
   }

   private static Stream<Arguments> textosInvalidos() {
      return Stream.of(
         Arguments.of("a".repeat(51), "Descricao"),
         Arguments.of("Salario", "b".repeat(256)),
         Arguments.of("", "Descricao"),
         Arguments.of("   ", "Descricao"),
         Arguments.of("Salario", ""),
         Arguments.of("Salario", "   ")
      );
   }

   @ParameterizedTest
   @MethodSource("textosInvalidos")
   void criarEEditar_textosInvalidos_devemRetornar400(String nome, String descricao) throws Exception {
      String auth = autenticar("arthur@email.com");
      String idRenda = criarRenda(auth, "Salario", "3500.00");
      String body = rendaBody(nome, descricao, "10.00", "2026-01-10");

      mvc.perform(post("/renda")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
         .andExpect(status().isBadRequest());

      mvc.perform(put("/renda/id-renda/" + idRenda)
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
         .andExpect(status().isBadRequest());
   }

   @Test
   void criar_variasRendasNoMesmoMes_devePermitirTodas() throws Exception {
      String auth = autenticar("arthur@email.com");

      criarRenda(auth, "Salario", "3500.00");
      criarRenda(auth, "Salario", "3500.00");

      mvc.perform(get("/renda").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(2))
         .andExpect(jsonPath("$.content[0].mesReferencia").value("2026-01-01"))
         .andExpect(jsonPath("$.content[1].mesReferencia").value("2026-01-01"));
   }

   @Test
   void listar_comMaisDe20Rendas_deveRetornarSoAs20Maiores() throws Exception {
      String auth = autenticar("arthur@email.com");
      for (int valor = 1; valor <= 21; valor++) {
         criarRenda(auth, "Renda " + valor, valor + ".00");
      }

      mvc.perform(get("/renda").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(20))
         .andExpect(jsonPath("$.content[0].nome").value("Renda 21"))
         .andExpect(jsonPath("$.content[19].nome").value("Renda 2"));
   }

   @Test
   void listar_comPageNumberEPageSize_deveRetornarAPaginaPedidaEOsMetadados() throws Exception {
      String auth = autenticar("arthur@email.com");
      for (int valor = 1; valor <= 5; valor++) {
         criarRenda(auth, "Renda " + valor, valor + ".00");
      }

      mvc.perform(get("/renda").param("pageNumber", "2").param("pageSize", "2").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(2))
         .andExpect(jsonPath("$.content[0].nome").value("Renda 3"))
         .andExpect(jsonPath("$.content[1].nome").value("Renda 2"))
         .andExpect(jsonPath("$.number").value(1))
         .andExpect(jsonPath("$.size").value(2))
         .andExpect(jsonPath("$.totalElements").value(5))
         .andExpect(jsonPath("$.totalPages").value(3));
   }

   @Test
   void listar_comParametrosInvalidos_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get("/renda").param("pageNumber", "0").header("Authorization", auth))
         .andExpect(status().isBadRequest());
      mvc.perform(get("/renda").param("pageSize", "51").header("Authorization", auth))
         .andExpect(status().isBadRequest());
      mvc.perform(get("/renda").param("pageSize", "abc").header("Authorization", auth))
         .andExpect(status().isBadRequest());
   }

   @Test
   void buscarEditarExcluir_rendaInexistenteOuDeOutroUsuario_deveRetornar404() throws Exception {
      String authA = autenticar("a@email.com");
      String authB = autenticar("b@email.com");
      String idRendaDeA = criarRenda(authA, "Salario", "3500.00");

      mvc.perform(get("/renda/id-renda/" + idRendaDeA).header("Authorization", authB))
         .andExpect(status().isNotFound());

      mvc.perform(put("/renda/id-renda/" + idRendaDeA)
            .header("Authorization", authB)
            .contentType(MediaType.APPLICATION_JSON)
            .content(rendaBody("Invadido", "Descricao", "1.00", "2026-01-10")))
         .andExpect(status().isNotFound());

      mvc.perform(delete("/renda/id-renda/" + idRendaDeA).header("Authorization", authB))
         .andExpect(status().isNotFound());

      mvc.perform(get("/renda/id-renda/" + UUID.randomUUID()).header("Authorization", authA))
         .andExpect(status().isNotFound());

      mvc.perform(get("/renda").header("Authorization", authB))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(0));

      // a renda de A não foi afetada pela tentativa de B
      mvc.perform(get("/renda/id-renda/" + idRendaDeA).header("Authorization", authA))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.nome").value("Salario"));
   }

   @Test
   void endpoints_semToken_devemRetornar401() throws Exception {
      String id = UUID.randomUUID().toString();
      String body = rendaBody("Salario", "Descricao", "10.00", "2026-01-10");

      mvc.perform(post("/renda").contentType(MediaType.APPLICATION_JSON).content(body))
         .andExpect(status().isUnauthorized());
      mvc.perform(get("/renda")).andExpect(status().isUnauthorized());
      mvc.perform(get("/renda/id-renda/" + id)).andExpect(status().isUnauthorized());
      mvc.perform(put("/renda/id-renda/" + id).contentType(MediaType.APPLICATION_JSON).content(body))
         .andExpect(status().isUnauthorized());
      mvc.perform(delete("/renda/id-renda/" + id)).andExpect(status().isUnauthorized());
   }

   @Test
   void idMalformado_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get("/renda/id-renda/nao-e-uuid").header("Authorization", auth))
         .andExpect(status().isBadRequest());
      mvc.perform(delete("/renda/id-renda/nao-e-uuid").header("Authorization", auth))
         .andExpect(status().isBadRequest());
   }
}
