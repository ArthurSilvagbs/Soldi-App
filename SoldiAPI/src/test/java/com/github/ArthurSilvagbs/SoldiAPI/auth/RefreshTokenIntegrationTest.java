package com.github.ArthurSilvagbs.SoldiAPI.auth;

import com.github.ArthurSilvagbs.SoldiAPI.IntegrationTestBase;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RefreshTokenIntegrationTest extends IntegrationTestBase {

   private static final String EMAIL = "arthur@email.com";
   private static final String SENHA = "senha12345";

   @Test
   void refresh_deveDevolverNovoParDeTokensQueFunciona() throws Exception {
      String antigo = registrarEObterRefreshToken();

      String corpo = renovar(antigo)
         .andExpect(status().isOk())
         .andReturn().getResponse().getContentAsString();
      String accessToken = JsonPath.read(corpo, "$.token");
      String novo = JsonPath.read(corpo, "$.refreshToken");

      assertThat(novo).isNotEqualTo(antigo);
      // 404 = autenticado, mas sem categorias.
      mvc.perform(get("/categoria").header("Authorization", "Bearer " + accessToken))
         .andExpect(status().isNotFound());
   }

   @Test
   void refresh_reutilizandoTokenJaUsado_deveRevogarTodasAsSessoes() throws Exception {
      String antigo = registrarEObterRefreshToken();
      String novo = JsonPath.read(
         renovar(antigo).andReturn().getResponse().getContentAsString(), "$.refreshToken");

      renovar(antigo).andExpect(status().isUnauthorized());
      renovar(novo).andExpect(status().isUnauthorized());
   }

   @Test
   void refresh_tokenExpirado_deveRetornar401() throws Exception {
      String token = registrarEObterRefreshToken();
      jdbc.update("UPDATE refresh_token SET expires_at = now() - interval '2 days'");

      renovar(token).andExpect(status().isUnauthorized());
   }

   @Test
   void refresh_tokenDesconhecido_deveRetornar401() throws Exception {
      renovar("nao-existe").andExpect(status().isUnauthorized());
   }

   @Test
   void refresh_tokenEmBranco_deveRetornar400() throws Exception {
      renovar("").andExpect(status().isBadRequest());
   }

   @Test
   void logout_deveInvalidarORefreshToken() throws Exception {
      String token = registrarEObterRefreshToken();

      mvc.perform(post("/auth/logout")
            .contentType(MediaType.APPLICATION_JSON)
            .content(corpoRefresh(token)))
         .andExpect(status().isNoContent());

      renovar(token).andExpect(status().isUnauthorized());
   }

   @Test
   void banco_naoDeveGuardarOTokenEmTextoPuro() throws Exception {
      String token = registrarEObterRefreshToken();

      String guardado = jdbc.queryForObject("SELECT token_hash FROM refresh_token", String.class);

      assertThat(guardado).hasSize(64).isNotEqualTo(token);
   }

   private String registrarEObterRefreshToken() throws Exception {
      registrar("Arthur", EMAIL, SENHA);
      String corpo = mvc.perform(post("/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"email":"%s","senha":"%s"}
               """.formatted(EMAIL, SENHA)))
         .andExpect(status().isOk())
         .andReturn().getResponse().getContentAsString();
      return JsonPath.read(corpo, "$.refreshToken");
   }

   private ResultActions renovar(String refreshToken) throws Exception {
      return mvc.perform(post("/auth/refresh")
         .contentType(MediaType.APPLICATION_JSON)
         .content(corpoRefresh(refreshToken)));
   }

   private String corpoRefresh(String refreshToken) {
      return """
         {"refreshToken":"%s"}
         """.formatted(refreshToken);
   }
}
