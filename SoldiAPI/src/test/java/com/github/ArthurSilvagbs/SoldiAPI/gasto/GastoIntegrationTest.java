package com.github.ArthurSilvagbs.SoldiAPI.gasto;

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

class GastoIntegrationTest extends IntegrationTestBase {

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

   private String gastoBody(String idCategoria, String descricao, String valor, String data) {
      return """
         {"idCategoria":"%s","descricao":"%s","valor":%s,"data":"%s"}
         """.formatted(idCategoria, descricao, valor, data);
   }

   private String criarGasto(String auth, String idCategoria, String descricao, String valor, String data) throws Exception {
      String body = mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoria, descricao, valor, data)))
         .andExpect(status().isCreated())
         .andReturn().getResponse().getContentAsString();
      return JsonPath.read(body, "$.idGasto");
   }

   @Test
   void listar_comPageNumberEPageSize_deveRetornarAPaginaPedidaNasTresRotas() throws Exception {
      String auth = autenticar("arthur@email.com");
      String idCategoria = criarCategoria(auth, "Mercado");
      for (int dia = 1; dia <= 5; dia++) {
         criarGasto(auth, idCategoria, "Gasto " + dia, "10.00", "2026-01-0" + dia);
      }

      mvc.perform(get("/gasto").param("pageNumber", "2").param("pageSize", "2").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(2))
         .andExpect(jsonPath("$.content[0].descricao").value("Gasto 3"))
         .andExpect(jsonPath("$.totalElements").value(5))
         .andExpect(jsonPath("$.totalPages").value(3));

      mvc.perform(get("/gasto/valor/10.00").param("pageNumber", "3").param("pageSize", "2").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(1))
         .andExpect(jsonPath("$.content[0].descricao").value("Gasto 1"));

      mvc.perform(get("/gasto/id-categoria/" + idCategoria).param("pageSize", "3").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(3))
         .andExpect(jsonPath("$.totalPages").value(2));
   }

   @Test
   void listar_comParametrosInvalidos_deveRetornar400NasTresRotas() throws Exception {
      String auth = autenticar("arthur@email.com");
      String idCategoria = criarCategoria(auth, "Mercado");

      for (String rota : new String[]{"/gasto", "/gasto/valor/10.00", "/gasto/id-categoria/" + idCategoria}) {
         mvc.perform(get(rota).param("pageNumber", "0").header("Authorization", auth))
            .andExpect(status().isBadRequest());
         mvc.perform(get(rota).param("pageSize", "51").header("Authorization", auth))
            .andExpect(status().isBadRequest());
      }
   }

   @Test
   void fluxoFeliz_criarBuscarListarEditarEExcluir() throws Exception {
      String auth = autenticar("arthur@email.com");
      String idCategoria = criarCategoria(auth, "Mercado");
      String idOutraCategoria = criarCategoria(auth, "Lazer");

      // criar
      String body = mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoria, "Compras do mes", "150.50", "2026-01-10")))
         .andExpect(status().isCreated())
         .andExpect(jsonPath("$.descricao").value("Compras do mes"))
         .andExpect(jsonPath("$.valor").value(150.50))
         .andExpect(jsonPath("$.idGasto").exists())
         .andExpect(jsonPath("$.idUser").exists())
         .andReturn().getResponse().getContentAsString();
      String idGasto = JsonPath.read(body, "$.idGasto");

      // buscar por id
      mvc.perform(get("/gasto/id-gasto/" + idGasto).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.descricao").value("Compras do mes"));

      // listar
      mvc.perform(get("/gasto").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(1));

      // buscar por valor
      mvc.perform(get("/gasto/valor/150.50").header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(1))
         .andExpect(jsonPath("$.content[0].idGasto").value(idGasto));

      // buscar por categoria
      mvc.perform(get("/gasto/id-categoria/" + idCategoria).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(1));

      // editar para outra categoria minha válida
      mvc.perform(put("/gasto/id-gasto/" + idGasto)
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idOutraCategoria, "Compras do mes editado", "200.00", "2026-01-15")))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.descricao").value("Compras do mes editado"))
         .andExpect(jsonPath("$.valor").value(200.00));

      // excluir
      mvc.perform(delete("/gasto/id-gasto/" + idGasto).header("Authorization", auth))
         .andExpect(status().isNoContent());

      mvc.perform(get("/gasto/id-gasto/" + idGasto).header("Authorization", auth))
         .andExpect(status().isNotFound());
   }

   @Test
   void criar_valorZeroOuNegativo_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");
      String idCategoria = criarCategoria(auth, "Mercado");

      mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoria, "Compra", "0.00", "2026-01-10")))
         .andExpect(status().isBadRequest());

      mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoria, "Compra", "-10.00", "2026-01-10")))
         .andExpect(status().isBadRequest());
   }

   @Test
   void criar_valorComTresCasasDecimais_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");
      String idCategoria = criarCategoria(auth, "Mercado");

      mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoria, "Compra", "150.555", "2026-01-10")))
         .andExpect(status().isBadRequest());
   }

   @Test
   void criar_categoriaAusente_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"descricao":"Compra","valor":150.00,"data":"2026-01-10"}
               """))
         .andExpect(status().isBadRequest());
   }

   @Test
   void criar_descricaoAusenteOuEmBranco_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");
      String idCategoria = criarCategoria(auth, "Mercado");

      mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"idCategoria":"%s","valor":150.00,"data":"2026-01-10"}
               """.formatted(idCategoria)))
         .andExpect(status().isBadRequest());

      mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoria, "   ", "150.00", "2026-01-10")))
         .andExpect(status().isBadRequest());
   }

   @Test
   void criar_descricaoCom256Caracteres_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");
      String idCategoria = criarCategoria(auth, "Mercado");

      mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoria, "a".repeat(256), "150.00", "2026-01-10")))
         .andExpect(status().isBadRequest());
   }

   @Test
   void criar_dataAusente_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");
      String idCategoria = criarCategoria(auth, "Mercado");

      mvc.perform(post("/gasto")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"idCategoria":"%s","descricao":"Compra","valor":150.00}
               """.formatted(idCategoria)))
         .andExpect(status().isBadRequest());
   }

   @Test
   void criar_categoriaInexistenteOuDeOutroUsuario_deveRetornar404() throws Exception {
      String authA = autenticar("a@email.com");
      String authB = autenticar("b@email.com");
      String idCategoriaDeB = criarCategoria(authB, "Transporte");

      mvc.perform(post("/gasto")
            .header("Authorization", authA)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoriaDeB, "Compra", "150.00", "2026-01-10")))
         .andExpect(status().isNotFound());

      mvc.perform(post("/gasto")
            .header("Authorization", authA)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(java.util.UUID.randomUUID().toString(), "Compra", "150.00", "2026-01-10")))
         .andExpect(status().isNotFound());
   }

   @Test
   void buscarEditarExcluir_gastoInexistenteOuDeOutroUsuario_deveRetornar404() throws Exception {
      String authA = autenticar("a@email.com");
      String authB = autenticar("b@email.com");
      String idCategoriaDeA = criarCategoria(authA, "Mercado");
      String idGastoDeA = criarGasto(authA, idCategoriaDeA, "Compra", "150.00", "2026-01-10");

      mvc.perform(get("/gasto/id-gasto/" + idGastoDeA).header("Authorization", authB))
         .andExpect(status().isNotFound());

      mvc.perform(put("/gasto/id-gasto/" + idGastoDeA)
            .header("Authorization", authB)
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoriaDeA, "Invadido", "999.00", "2026-01-11")))
         .andExpect(status().isNotFound());

      mvc.perform(delete("/gasto/id-gasto/" + idGastoDeA).header("Authorization", authB))
         .andExpect(status().isNotFound());

      mvc.perform(get("/gasto/id-gasto/" + java.util.UUID.randomUUID()).header("Authorization", authA))
         .andExpect(status().isNotFound());

      // confirma que o gasto de A não foi afetado pela tentativa de B
      mvc.perform(get("/gasto/id-gasto/" + idGastoDeA).header("Authorization", authA))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.descricao").value("Compra"));
   }

   @Test
   void buscarPorCategoria_categoriaInexistenteOuDeOutroUsuario_deveRetornar404() throws Exception {
      String authA = autenticar("a@email.com");
      String authB = autenticar("b@email.com");
      String idCategoriaDeB = criarCategoria(authB, "Transporte");

      mvc.perform(get("/gasto/id-categoria/" + idCategoriaDeB).header("Authorization", authA))
         .andExpect(status().isNotFound());

      mvc.perform(get("/gasto/id-categoria/" + java.util.UUID.randomUUID()).header("Authorization", authA))
         .andExpect(status().isNotFound());
   }

   @Test
   void gastosDeUmUsuario_nuncaAparecemParaOutroUsuario() throws Exception {
      String authA = autenticar("a@email.com");
      String authB = autenticar("b@email.com");
      String idCategoriaA = criarCategoria(authA, "Mercado");
      String idCategoriaB = criarCategoria(authB, "Transporte");
      criarGasto(authA, idCategoriaA, "Gasto de A", "150.00", "2026-01-10");
      criarGasto(authB, idCategoriaB, "Gasto de B", "80.00", "2026-01-10");

      mvc.perform(get("/gasto").header("Authorization", authA))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(1))
         .andExpect(jsonPath("$.content[0].descricao").value("Gasto de A"));

      mvc.perform(get("/gasto/valor/150.00").header("Authorization", authB))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content.length()").value(0));
   }

   @Test
   void endpoints_semToken_devemRetornar401() throws Exception {
      String idCategoriaQualquer = java.util.UUID.randomUUID().toString();

      mvc.perform(post("/gasto")
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoriaQualquer, "Compra", "150.00", "2026-01-10")))
         .andExpect(status().isUnauthorized());
      mvc.perform(get("/gasto/id-gasto/" + java.util.UUID.randomUUID())).andExpect(status().isUnauthorized());
      mvc.perform(get("/gasto/valor/150.00")).andExpect(status().isUnauthorized());
      mvc.perform(get("/gasto")).andExpect(status().isUnauthorized());
      mvc.perform(get("/gasto/id-categoria/" + idCategoriaQualquer)).andExpect(status().isUnauthorized());
      mvc.perform(put("/gasto/id-gasto/" + java.util.UUID.randomUUID())
            .contentType(MediaType.APPLICATION_JSON)
            .content(gastoBody(idCategoriaQualquer, "Compra", "150.00", "2026-01-10")))
         .andExpect(status().isUnauthorized());
      mvc.perform(delete("/gasto/id-gasto/" + java.util.UUID.randomUUID())).andExpect(status().isUnauthorized());
   }

   @Test
   void idMalformado_deveRetornar400() throws Exception {
      String auth = autenticar("arthur@email.com");

      mvc.perform(get("/gasto/id-gasto/nao-e-uuid").header("Authorization", auth))
         .andExpect(status().isBadRequest());
      mvc.perform(delete("/gasto/id-gasto/nao-e-uuid").header("Authorization", auth))
         .andExpect(status().isBadRequest());
      mvc.perform(get("/gasto/id-categoria/nao-e-uuid").header("Authorization", auth))
         .andExpect(status().isBadRequest());
   }
}
