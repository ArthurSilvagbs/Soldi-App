package com.github.ArthurSilvagbs.SoldiAPI.cartao;

import com.github.ArthurSilvagbs.SoldiAPI.IntegrationTestBase;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CartaoIntegrationTest extends IntegrationTestBase {

   private static final String NUBANK = """
      {"nome":"Nubank","limite":5000.00,"diaFechamento":3,"diaVencimento":10,"cor":"#534AB7"}
      """;
   private static final String INTER = """
      {"nome":"Inter","limite":800.50,"diaFechamento":20,"diaVencimento":28,"cor":"#993C1D"}
      """;

   private String criar(String auth, String json) throws Exception {
      String body = mvc.perform(post("/cartao")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
         .andExpect(status().isCreated())
         .andReturn().getResponse().getContentAsString();
      return JsonPath.read(body, "$.idCartao");
   }

   @Test
   void fluxoFeliz_criarBuscarListarAtualizarEExcluir() throws Exception {
      String auth = autenticar("arthur@email.com");
      String id = criar(auth, NUBANK);
      criar(auth, INTER);

      mvc.perform(get("/cartao/" + id).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.nome").value("Nubank"))
         .andExpect(jsonPath("$.limite").value(5000.00))
         .andExpect(jsonPath("$.diaFechamento").value(3))
         .andExpect(jsonPath("$.diaVencimento").value(10))
         .andExpect(jsonPath("$.cor").value("#534AB7"))
         .andExpect(jsonPath("$.createdAt").isNotEmpty());

      mvc.perform(get("/cartao").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.length()").value(2))
         .andExpect(jsonPath("$[0].nome").value("Inter"));

      mvc.perform(put("/cartao/" + id)
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"nome":"Nubank Ultra","limite":9000.00,"diaFechamento":5,"diaVencimento":12,"cor":"#0F6E56"}
               """))
         .andExpect(status().isOk());

      mvc.perform(get("/cartao/" + id).header("Authorization", auth))
         .andExpect(jsonPath("$.nome").value("Nubank Ultra"))
         .andExpect(jsonPath("$.limite").value(9000.00))
         .andExpect(jsonPath("$.diaFechamento").value(5))
         .andExpect(jsonPath("$.diaVencimento").value(12))
         .andExpect(jsonPath("$.cor").value("#0F6E56"));

      mvc.perform(delete("/cartao/" + id).header("Authorization", auth))
         .andExpect(status().isNoContent());

      mvc.perform(get("/cartao/" + id).header("Authorization", auth))
         .andExpect(status().isNotFound());
   }

   @Test
   void listar_semCartoes_deveRetornarListaVazia() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get("/cartao").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.length()").value(0));
   }

   @ParameterizedTest
   @ValueSource(strings = {
      "{\"nome\":\" \",\"limite\":100,\"diaFechamento\":3,\"diaVencimento\":10,\"cor\":\"#534AB7\"}",
      "{\"nome\":\"Nubank\",\"limite\":0,\"diaFechamento\":3,\"diaVencimento\":10,\"cor\":\"#534AB7\"}",
      "{\"nome\":\"Nubank\",\"limite\":100,\"diaFechamento\":0,\"diaVencimento\":10,\"cor\":\"#534AB7\"}",
      "{\"nome\":\"Nubank\",\"limite\":100,\"diaFechamento\":3,\"diaVencimento\":32,\"cor\":\"#534AB7\"}",
      "{\"nome\":\"Nubank\",\"limite\":100,\"diaVencimento\":10,\"cor\":\"#534AB7\"}",
      "{\"nome\":\"Nubank\",\"limite\":100,\"diaFechamento\":3,\"diaVencimento\":10}",
      "{\"nome\":\"Nubank\",\"limite\":100,\"diaFechamento\":3,\"diaVencimento\":10,\"cor\":\"roxo\"}"
   })
   void criarEEditar_dadosInvalidos_devemRetornar400(String json) throws Exception {
      String auth = autenticar("arthur@email.com");
      String id = criar(auth, NUBANK);

      mvc.perform(post("/cartao")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
         .andExpect(status().isBadRequest());
      mvc.perform(put("/cartao/" + id)
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
         .andExpect(status().isBadRequest());
   }

   @Test
   void cartaoDeOutroUsuario_deveRetornar404EContinuarIntacto() throws Exception {
      String authA = autenticar("a@email.com");
      String authB = autenticar("b@email.com");
      String idDeA = criar(authA, NUBANK);

      mvc.perform(get("/cartao/" + idDeA).header("Authorization", authB))
         .andExpect(status().isNotFound());
      mvc.perform(put("/cartao/" + idDeA)
            .header("Authorization", authB)
            .contentType(MediaType.APPLICATION_JSON)
            .content(INTER))
         .andExpect(status().isNotFound());
      mvc.perform(delete("/cartao/" + idDeA).header("Authorization", authB))
         .andExpect(status().isNotFound());
      mvc.perform(get("/cartao").header("Authorization", authB))
         .andExpect(jsonPath("$.length()").value(0));

      mvc.perform(get("/cartao/" + idDeA).header("Authorization", authA))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.nome").value("Nubank"));
   }

   @Test
   void endpoints_semToken_devemRetornar401() throws Exception {
      String rota = "/cartao/" + UUID.randomUUID();

      mvc.perform(get("/cartao")).andExpect(status().isUnauthorized());
      mvc.perform(get(rota)).andExpect(status().isUnauthorized());
      mvc.perform(delete(rota)).andExpect(status().isUnauthorized());
      mvc.perform(post("/cartao").contentType(MediaType.APPLICATION_JSON).content(NUBANK))
         .andExpect(status().isUnauthorized());
      mvc.perform(put(rota).contentType(MediaType.APPLICATION_JSON).content(NUBANK))
         .andExpect(status().isUnauthorized());
   }
}
