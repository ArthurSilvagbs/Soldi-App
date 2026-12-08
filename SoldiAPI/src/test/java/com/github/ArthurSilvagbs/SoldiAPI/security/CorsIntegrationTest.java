package com.github.ArthurSilvagbs.SoldiAPI.security;

import com.github.ArthurSilvagbs.SoldiAPI.IntegrationTestBase;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CorsIntegrationTest extends IntegrationTestBase {

   private static final String FRONT = "http://localhost:3000";

   @Test
   void preflight_deOrigemPermitida_devePassarSemToken() throws Exception {
      mvc.perform(options("/categoria")
            .header("Origin", FRONT)
            .header("Access-Control-Request-Method", "GET")
            .header("Access-Control-Request-Headers", "Authorization"))
         .andExpect(status().isOk())
         .andExpect(header().string("Access-Control-Allow-Origin", FRONT));
   }

   @Test
   void preflight_deOrigemDesconhecida_deveSerRecusado() throws Exception {
      mvc.perform(options("/categoria")
            .header("Origin", "http://outro-site.com")
            .header("Access-Control-Request-Method", "GET"))
         .andExpect(status().isForbidden())
         .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
   }

   @Test
   void erro401_deveTerHeaderCors_paraOFrontConseguirLer() throws Exception {
      mvc.perform(get("/categoria").header("Origin", FRONT))
         .andExpect(status().isUnauthorized())
         .andExpect(header().string("Access-Control-Allow-Origin", FRONT));
   }
}
