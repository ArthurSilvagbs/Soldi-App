package com.github.ArthurSilvagbs.SoldiAPI.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.List;

/**
 * Libera o navegador a chamar a API a partir das origens do front.
 * Os tokens trafegam no header e no corpo (não em cookie), por isso
 * allowCredentials fica desligado.
 */
@Configuration
public class CorsConfig {

   @Bean
   public CorsConfigurationSource corsConfigurationSource(
      @Value("${app.cors.allowed-origins:http://localhost:3000}") List<String> origensPermitidas
   ) {
      CorsConfiguration config = new CorsConfiguration();
      config.setAllowedOrigins(origensPermitidas);
      config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
      config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
      config.setMaxAge(Duration.ofHours(1));

      UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
      source.registerCorsConfiguration("/**", config);
      return source;
   }
}
