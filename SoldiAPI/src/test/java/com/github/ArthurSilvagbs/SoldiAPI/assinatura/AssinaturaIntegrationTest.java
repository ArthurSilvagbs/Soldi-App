package com.github.ArthurSilvagbs.SoldiAPI.assinatura;

import com.github.ArthurSilvagbs.SoldiAPI.IntegrationTestBase;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AssinaturaIntegrationTest extends IntegrationTestBase {

   private final LocalDate hoje = LocalDate.now();

   private String auth;
   private String idCategoria;
   private String idCartao;

   @BeforeEach
   void preparar() throws Exception {
      auth = autenticar("arthur@email.com");
      idCategoria = criar("/categoria", """
         {"nome":"Streaming"}
         """, "$.idCategoria");
      idCartao = criar("/cartao", """
         {"nome":"Nubank","limite":100.00,"diaFechamento":3,"diaVencimento":10,"cor":"#534AB7"}
         """, "$.idCartao");
   }

   private String criar(String rota, String json, String campo) throws Exception {
      String body = mvc.perform(post(rota)
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
         .andExpect(status().isCreated())
         .andReturn().getResponse().getContentAsString();
      return JsonPath.read(body, campo);
   }

   private ResultActions assinar(String valor, LocalDate primeiraCobranca) throws Exception {
      return mvc.perform(post("/assinatura")
         .header("Authorization", auth)
         .contentType(MediaType.APPLICATION_JSON)
         .content("""
            {"idCartao":"%s","idCategoria":"%s","descricao":"Netflix","valor":%s,"primeiraCobranca":"%s"}
            """.formatted(idCartao, idCategoria, valor, primeiraCobranca)));
   }

   private ResultActions buscarFaturas() throws Exception {
      return mvc.perform(get("/fatura/cartao/" + idCartao).header("Authorization", auth)).andExpect(status().isOk());
   }

   private ResultActions buscarAssinaturas() throws Exception {
      return mvc.perform(get("/assinatura/cartao/" + idCartao).header("Authorization", auth)).andExpect(status().isOk());
   }

   private String lerId(ResultActions resposta, String campo) throws Exception {
      return JsonPath.read(resposta.andReturn().getResponse().getContentAsString(), campo);
   }

   private void verificarQuantidadeDeCobrancas(int quantidade) throws Exception {
      buscarFaturas().andExpect(jsonPath("$[*].itens[*]", hasSize(quantidade)));
   }

   private void alterarProximaCobranca(LocalDate data) {
      jdbc.update("UPDATE assinatura SET proxima_cobranca = ?, dia_cobranca = ?", data, data.getDayOfMonth());
   }

   @Test
   void cadastrar_comCobrancaHoje_deveLancarNaFaturaEAgendarProximoMes() throws Exception {
      assinar("39.90", hoje)
         .andExpect(status().isCreated())
         .andExpect(jsonPath("$.proximaCobranca").value(hoje.plusMonths(1).toString()));

      verificarQuantidadeDeCobrancas(1);
      buscarFaturas()
         .andExpect(jsonPath("$[0].itens[0].descricao").value("Netflix"))
         .andExpect(jsonPath("$[0].itens[0].assinatura").value(true))
         .andExpect(jsonPath("$[0].itens[0].dataCompra").value(hoje.toString()));
      buscarAssinaturas().andExpect(jsonPath("$.length()").value(1));
   }

   @Test
   void cadastrar_comCobrancaFutura_naoDeveLancarAinda() throws Exception {
      assinar("39.90", hoje.plusDays(1))
         .andExpect(status().isCreated())
         .andExpect(jsonPath("$.proximaCobranca").value(hoje.plusDays(1).toString()));

      verificarQuantidadeDeCobrancas(0);
   }

   @Test
   void cadastrar_comPrimeiraCobrancaAntiga_deveLancarSomenteAMaisRecente() throws Exception {
      assinar("39.90", hoje.minusYears(2)).andExpect(status().isCreated());

      verificarQuantidadeDeCobrancas(1);
   }

   @Test
   void cadastrar_semLimite_deveRetornar409ENaoSalvar() throws Exception {
      assinar("100.01", hoje).andExpect(status().isConflict());

      buscarAssinaturas().andExpect(jsonPath("$.length()").value(0));
   }

   @Test
   void cadastrar_dadosInvalidos_deveRetornar400() throws Exception {
      assinar("0", hoje).andExpect(status().isBadRequest());
   }

   @Test
   void buscarFaturas_comMesesPendentes_deveLancarUmaCobrancaPorMesSemRepetir() throws Exception {
      assinar("10.00", hoje.plusDays(1)).andExpect(status().isCreated());
      alterarProximaCobranca(hoje.withDayOfMonth(1).minusMonths(2));

      verificarQuantidadeDeCobrancas(3);
      verificarQuantidadeDeCobrancas(3);
      buscarAssinaturas()
         .andExpect(jsonPath("$[0].proximaCobranca").value(hoje.withDayOfMonth(1).plusMonths(1).toString()));
   }

   @Test
   void buscarFaturas_aoMesmoTempo_naoDeveDuplicarCobrancas() throws Exception {
      assinar("10.00", hoje.plusDays(1)).andExpect(status().isCreated());
      alterarProximaCobranca(hoje);

      Callable<Integer> busca = () -> mvc.perform(get("/fatura/cartao/" + idCartao).header("Authorization", auth))
         .andReturn().getResponse().getStatus();

      try (ExecutorService executor = Executors.newFixedThreadPool(5)) {
         List<Future<Integer>> respostas = executor.invokeAll(Collections.nCopies(5, busca));
         for (Future<Integer> resposta : respostas) {
            assertThat(resposta.get()).isEqualTo(200);
         }
      }

      verificarQuantidadeDeCobrancas(1);
   }

   @Test
   void cobranca_comFaturaDoMesJaPaga_deveIrParaAProximaFatura() throws Exception {
      assinar("10.00", hoje).andExpect(status().isCreated());
      mvc.perform(post("/fatura/" + lerId(buscarFaturas(), "$[0].idFatura") + "/pagar").header("Authorization", auth))
         .andExpect(status().isOk());
      alterarProximaCobranca(hoje);

      buscarFaturas()
         .andExpect(jsonPath("$.length()").value(2))
         .andExpect(jsonPath("$[0].itens.length()").value(1))
         .andExpect(jsonPath("$[1].paga").value(false))
         .andExpect(jsonPath("$[1].itens.length()").value(1));
   }

   @Test
   void cancelar_deveManterCobrancasLancadasEEncerrarAsProximas() throws Exception {
      assinar("10.00", hoje).andExpect(status().isCreated());
      String rota = "/assinatura/" + lerId(buscarAssinaturas(), "$[0].idAssinatura");

      mvc.perform(delete(rota).header("Authorization", auth)).andExpect(status().isNoContent());
      mvc.perform(delete(rota).header("Authorization", auth)).andExpect(status().isNotFound());

      buscarAssinaturas().andExpect(jsonPath("$.length()").value(0));
      verificarQuantidadeDeCobrancas(1);
   }

   @Test
   void excluirCartao_comAssinaturaSemCobrancas_deveExcluirAAssinatura() throws Exception {
      assinar("10.00", hoje.plusDays(1)).andExpect(status().isCreated());

      mvc.perform(delete("/cartao/" + idCartao).header("Authorization", auth)).andExpect(status().isNoContent());

      assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM assinatura", Integer.class)).isZero();
   }

   @Test
   void assinaturaDeOutroUsuario_deveRetornar404() throws Exception {
      assinar("10.00", hoje).andExpect(status().isCreated());
      String rota = "/assinatura/" + lerId(buscarAssinaturas(), "$[0].idAssinatura");
      String outro = autenticar("outro@email.com");

      mvc.perform(delete(rota).header("Authorization", outro)).andExpect(status().isNotFound());
      mvc.perform(get("/assinatura/cartao/" + idCartao).header("Authorization", outro)).andExpect(status().isNotFound());
   }

   @Test
   void endpoints_semToken_devemRetornar401() throws Exception {
      mvc.perform(get("/assinatura/cartao/" + idCartao)).andExpect(status().isUnauthorized());
      mvc.perform(delete("/assinatura/" + UUID.randomUUID())).andExpect(status().isUnauthorized());
   }
}
