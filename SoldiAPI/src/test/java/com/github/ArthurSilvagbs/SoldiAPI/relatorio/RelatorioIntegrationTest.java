package com.github.ArthurSilvagbs.SoldiAPI.relatorio;

import com.github.ArthurSilvagbs.SoldiAPI.IntegrationTestBase;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RelatorioIntegrationTest extends IntegrationTestBase {

   private static final String ROTA = "/relatorio/despesas-mes-atual";

   private String criarCategoria(String auth, String nome) throws Exception {
      String body = mvc.perform(post("/categoria")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"nome":"%s"}
               """.formatted(nome)))
         .andExpect(status().isCreated())
         .andReturn().getResponse().getContentAsString();
      return JsonPath.read(body, "$.idCategoria");
   }

   private void criarGasto(String auth, String idCategoria, String valor, LocalDate data) throws Exception {
      mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"idCategoria":"%s","descricao":"Gasto","valor":%s,"data":"%s"}
               """.formatted(idCategoria, valor, data)))
         .andExpect(status().isCreated());
   }

   @Test
   void despesasMesAtual_deveSomarSomenteGastosDoMesCorrenteDoUsuario() throws Exception {
      YearMonth mes = YearMonth.now();
      String auth = autenticar("arthur@email.com");
      String authOutro = autenticar("outro@email.com");
      String categoria = criarCategoria(auth, "Mercado");
      String categoriaOutro = criarCategoria(authOutro, "Mercado");

      criarGasto(auth, categoria, "100.00", mes.atDay(1));
      criarGasto(auth, categoria, "50.50", mes.atEndOfMonth());
      criarGasto(auth, categoria, "999.00", mes.minusMonths(1).atEndOfMonth());
      criarGasto(auth, categoria, "888.00", mes.plusMonths(1).atDay(1));
      criarGasto(authOutro, categoriaOutro, "777.00", mes.atDay(15));

      mvc.perform(get(ROTA).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.valor").value(150.50));
   }

   @Test
   void despesasMesAtual_semGastos_deveRetornarZero() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.valor").value(0));
   }

   @Test
   void despesasMesAtual_semToken_deveRetornar401() throws Exception {
      mvc.perform(get(ROTA))
         .andExpect(status().isUnauthorized());
   }

   // ---------- receitas do mês atual ----------

   private static final String ROTA_RECEITAS = "/relatorio/receitas-mes-atual";

   private void criarRenda(String auth, String valor, LocalDate mesReferencia) throws Exception {
      mvc.perform(post("/renda")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"nome":"Renda","descricao":"Descricao","valorLiquido":%s,"mesReferencia":"%s","mesFim":"%s"}
               """.formatted(valor, mesReferencia, mesReferencia)))
         .andExpect(status().isCreated());
   }

   @Test
   void receitasMesAtual_deveContarRendaSemPrazoAteOUsuarioEncerrar() throws Exception {
      String auth = autenticar("arthur@email.com");
      LocalDate inicio = YearMonth.now().minusMonths(6).atDay(1);
      String resposta = mvc.perform(post("/renda")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"nome":"Salario","descricao":"CLT","valorLiquido":3000,"mesReferencia":"%s"}
               """.formatted(inicio)))
         .andExpect(status().isCreated())
         .andReturn().getResponse().getContentAsString();
      String id = com.jayway.jsonpath.JsonPath.read(resposta, "$.idRenda");

      mvc.perform(get(ROTA_RECEITAS).header("Authorization", auth))
         .andExpect(jsonPath("$.valor").value(3000.0));

      mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/renda/id-renda/" + id)
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"nome":"Salario","descricao":"CLT","valorLiquido":3000,"mesReferencia":"%s","mesFim":"%s"}
               """.formatted(inicio, YearMonth.now().minusMonths(1).atDay(1))))
         .andExpect(status().isOk());

      mvc.perform(get(ROTA_RECEITAS).header("Authorization", auth))
         .andExpect(jsonPath("$.valor").value(0));
   }

   @Test
   void renda_comMesFimAntesDoInicio_deveSerRecusada() throws Exception {
      mvc.perform(post("/renda")
            .header("Authorization", autenticar("arthur@email.com"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"nome":"X","descricao":"X","valorLiquido":1,"mesReferencia":"2026-09-01","mesFim":"2026-08-01"}
               """))
         .andExpect(status().isBadRequest());
   }

   @Test
   void receitasMesAtual_deveSomarSomenteRendasDoMesCorrenteDoUsuario() throws Exception {
      YearMonth mes = YearMonth.now();
      String auth = autenticar("arthur@email.com");
      String authOutro = autenticar("outro@email.com");

      criarRenda(auth, "3000.00", mes.atDay(1));
      criarRenda(auth, "500.25", mes.atDay(20));
      criarRenda(auth, "999.00", mes.minusMonths(1).atDay(10));
      criarRenda(auth, "888.00", mes.plusMonths(1).atDay(10));
      criarRenda(authOutro, "777.00", mes.atDay(5));

      mvc.perform(get(ROTA_RECEITAS).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.valor").value(3500.25));
   }

   @Test
   void receitasMesAtual_semRendas_deveRetornarZero() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_RECEITAS).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.valor").value(0));
   }

   @Test
   void receitasMesAtual_semToken_deveRetornar401() throws Exception {
      mvc.perform(get(ROTA_RECEITAS))
         .andExpect(status().isUnauthorized());
   }

   // ---------- despesas por categoria ----------

   private static final String ROTA_POR_CATEGORIA = "/relatorio/despesas-por-categoria";

   @Test
   void despesasPorCategoria_deveAgruparGastosDoMesEscolhidoOrdenadosPeloMaiorTotal() throws Exception {
      String auth = autenticar("arthur@email.com");
      String authOutro = autenticar("outro@email.com");
      String mercado = criarCategoria(auth, "Mercado");
      String lazer = criarCategoria(auth, "Lazer");
      String categoriaOutro = criarCategoria(authOutro, "Mercado");

      criarGasto(auth, mercado, "100.00", LocalDate.of(2026, 3, 1));
      criarGasto(auth, mercado, "50.50", LocalDate.of(2026, 3, 31));
      criarGasto(auth, lazer, "200.00", LocalDate.of(2026, 3, 15));
      criarGasto(auth, mercado, "999.00", LocalDate.of(2026, 2, 28));
      criarGasto(auth, mercado, "888.00", LocalDate.of(2026, 4, 1));
      criarGasto(authOutro, categoriaOutro, "777.00", LocalDate.of(2026, 3, 10));

      mvc.perform(get(ROTA_POR_CATEGORIA)
            .param("mes", "3").param("ano", "2026")
            .header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.length()").value(2))
         .andExpect(jsonPath("$[0].idCategoria").value(lazer))
         .andExpect(jsonPath("$[0].nomeCategoria").value("Lazer"))
         .andExpect(jsonPath("$[0].total").value(200.00))
         .andExpect(jsonPath("$[1].idCategoria").value(mercado))
         .andExpect(jsonPath("$[1].nomeCategoria").value("Mercado"))
         .andExpect(jsonPath("$[1].total").value(150.50));
   }

   @Test
   void despesasPorCategoria_mesSemGastos_deveRetornarListaVazia() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_POR_CATEGORIA)
            .param("mes", "3").param("ano", "2026")
            .header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$").isEmpty());
   }

   @Test
   void despesasPorCategoria_mesInvalido_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_POR_CATEGORIA)
            .param("mes", "13").param("ano", "2026")
            .header("Authorization", auth))
         .andExpect(status().isBadRequest());
   }

   @Test
   void despesasPorCategoria_semParametros_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_POR_CATEGORIA).header("Authorization", auth))
         .andExpect(status().isBadRequest());
   }

   @Test
   void despesasPorCategoria_semToken_deveRetornar401() throws Exception {
      mvc.perform(get(ROTA_POR_CATEGORIA).param("mes", "3").param("ano", "2026"))
         .andExpect(status().isUnauthorized());
   }

   // ---------- despesas anual por categoria ----------

   private static final String ROTA_ANUAL_POR_CATEGORIA = "/relatorio/despesas-anual-por-categoria";

   @Test
   void despesasAnualPorCategoria_deveSomarOAnoInteiroOrdenadoPeloMaiorTotal() throws Exception {
      String auth = autenticar("arthur@email.com");
      String authOutro = autenticar("outro@email.com");
      String mercado = criarCategoria(auth, "Mercado");
      String lazer = criarCategoria(auth, "Lazer");
      String categoriaOutro = criarCategoria(authOutro, "Mercado");

      criarGasto(auth, mercado, "100.00", LocalDate.of(2026, 1, 15));
      criarGasto(auth, mercado, "50.50", LocalDate.of(2026, 12, 31));
      criarGasto(auth, lazer, "200.00", LocalDate.of(2026, 6, 10));
      criarGasto(auth, mercado, "999.00", LocalDate.of(2025, 12, 31));
      criarGasto(auth, mercado, "888.00", LocalDate.of(2027, 1, 1));
      criarGasto(authOutro, categoriaOutro, "777.00", LocalDate.of(2026, 3, 10));

      mvc.perform(get(ROTA_ANUAL_POR_CATEGORIA).param("ano", "2026").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.length()").value(2))
         .andExpect(jsonPath("$[0].nomeCategoria").value("Lazer"))
         .andExpect(jsonPath("$[0].total").value(200.00))
         .andExpect(jsonPath("$[1].nomeCategoria").value("Mercado"))
         .andExpect(jsonPath("$[1].total").value(150.50));
   }

   @Test
   void despesasAnualPorCategoria_anoSemGastos_deveRetornarListaVazia() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_ANUAL_POR_CATEGORIA).param("ano", "2026").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$").isEmpty());
   }

   @Test
   void despesasAnualPorCategoria_anoInvalido_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_ANUAL_POR_CATEGORIA).param("ano", "1999").header("Authorization", auth))
         .andExpect(status().isBadRequest());
   }

   @Test
   void despesasAnualPorCategoria_semParametro_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_ANUAL_POR_CATEGORIA).header("Authorization", auth))
         .andExpect(status().isBadRequest());
   }

   @Test
   void despesasAnualPorCategoria_semToken_deveRetornar401() throws Exception {
      mvc.perform(get(ROTA_ANUAL_POR_CATEGORIA).param("ano", "2026"))
         .andExpect(status().isUnauthorized());
   }

   // ---------- evolução anual ----------

   private static final String ROTA_EVOLUCAO = "/relatorio/evolucao-anual";

   @Test
   void evolucaoAnual_deveRetornarDozeMesesComReceitasDespesasESaldo() throws Exception {
      String auth = autenticar("arthur@email.com");
      String authOutro = autenticar("outro@email.com");
      String mercado = criarCategoria(auth, "Mercado");
      String categoriaOutro = criarCategoria(authOutro, "Mercado");

      criarRenda(auth, "3000.00", LocalDate.of(2026, 1, 10));
      criarRenda(auth, "500.25", LocalDate.of(2026, 1, 20));
      criarRenda(auth, "4000.00", LocalDate.of(2026, 3, 5));
      criarRenda(auth, "999.00", LocalDate.of(2025, 12, 5));
      criarGasto(auth, mercado, "100.00", LocalDate.of(2026, 1, 5));
      criarGasto(auth, mercado, "1000.00", LocalDate.of(2026, 3, 20));
      criarGasto(auth, mercado, "888.00", LocalDate.of(2027, 1, 1));
      criarRenda(authOutro, "777.00", LocalDate.of(2026, 1, 10));
      criarGasto(authOutro, categoriaOutro, "666.00", LocalDate.of(2026, 1, 10));

      mvc.perform(get(ROTA_EVOLUCAO).param("ano", "2026").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.length()").value(12))
         .andExpect(jsonPath("$[0].mes").value(1))
         .andExpect(jsonPath("$[0].receitas").value(3500.25))
         .andExpect(jsonPath("$[0].despesas").value(100.00))
         .andExpect(jsonPath("$[0].saldo").value(3400.25))
         .andExpect(jsonPath("$[1].mes").value(2))
         .andExpect(jsonPath("$[1].receitas").value(0))
         .andExpect(jsonPath("$[1].despesas").value(0))
         .andExpect(jsonPath("$[1].saldo").value(0))
         .andExpect(jsonPath("$[2].mes").value(3))
         .andExpect(jsonPath("$[2].receitas").value(4000.00))
         .andExpect(jsonPath("$[2].despesas").value(1000.00))
         .andExpect(jsonPath("$[2].saldo").value(3000.00))
         .andExpect(jsonPath("$[11].mes").value(12));
   }

   @Test
   void evolucaoAnual_semMovimentacao_deveRetornarDozeMesesZerados() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_EVOLUCAO).param("ano", "2026").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.length()").value(12))
         .andExpect(jsonPath("$[0].saldo").value(0))
         .andExpect(jsonPath("$[11].saldo").value(0));
   }

   @Test
   void evolucaoAnual_anoInvalido_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_EVOLUCAO).param("ano", "2101").header("Authorization", auth))
         .andExpect(status().isBadRequest());
   }

   @Test
   void evolucaoAnual_semParametro_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get(ROTA_EVOLUCAO).header("Authorization", auth))
         .andExpect(status().isBadRequest());
   }

   @Test
   void evolucaoAnual_semToken_deveRetornar401() throws Exception {
      mvc.perform(get(ROTA_EVOLUCAO).param("ano", "2026"))
         .andExpect(status().isUnauthorized());
   }
}
