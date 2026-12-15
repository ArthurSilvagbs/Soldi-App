package com.github.ArthurSilvagbs.SoldiAPI.renda;

import com.github.ArthurSilvagbs.SoldiAPI.TestcontainersConfiguration;
import com.github.ArthurSilvagbs.SoldiAPI.user.Role;
import com.github.ArthurSilvagbs.SoldiAPI.user.User;
import com.github.ArthurSilvagbs.SoldiAPI.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** Testa as consultas JPQL do repository contra um Postgres real. */
@DataJpaTest(properties = {"JWT_SECRET=teste", "POSTGRES_USER=test", "POSTGRES_PASSWORD=test"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class RendaRepositoryTest {

   @Autowired
   private RendaRepository repository;

   @Autowired
   private UserRepository userRepository;

   private UUID idA;
   private UUID idB;

   @BeforeEach
   void prepararUsuarios() {
      repository.deleteAll();
      userRepository.deleteAll();
      idA = userRepository.saveAndFlush(new User("A", "a@email.com", "hash", Role.USER)).getIdUser();
      idB = userRepository.saveAndFlush(new User("B", "b@email.com", "hash", Role.USER)).getIdUser();
   }

   private Renda novaRenda(UUID idUser, String nome, String valor) {
      return repository.saveAndFlush(
         new Renda(idUser, nome, "Descricao", new BigDecimal(valor), LocalDate.of(2026, 1, 1), null));
   }

   @Test
   void findByIdRendaAndIdUser_deveRetornarSoParaODono() {
      Renda renda = novaRenda(idA, "Salario", "3500.00");

      assertThat(repository.findByIdRendaAndIdUser(renda.getIdRenda(), idA)).isPresent();
      assertThat(repository.findByIdRendaAndIdUser(renda.getIdRenda(), idB)).isEmpty();
      assertThat(repository.findByIdRendaAndIdUser(UUID.randomUUID(), idA)).isEmpty();
   }

   @Test
   void findByIdUser_deveListarSomenteDoUsuarioOrdenadoPorValorDesc() {
      novaRenda(idA, "Menor", "100.00");
      novaRenda(idA, "Maior", "5000.00");
      novaRenda(idB, "De outro usuario", "900.00");

      var pagina = repository.findByIdUser(idA, PageRequest.of(0, 20, Sort.by("valorLiquido").descending()));

      assertThat(pagina.getContent()).extracting(Renda::getNome).containsExactly("Maior", "Menor");
      assertThat(repository.findByIdUser(UUID.randomUUID(), PageRequest.of(0, 20)).getContent()).isEmpty();
   }

   private void renda(UUID idUser, String valor, LocalDate mesReferencia, LocalDate mesFim) {
      repository.saveAndFlush(new Renda(idUser, "Renda", "Descricao", new BigDecimal(valor), mesReferencia, mesFim));
   }

   @Test
   void findAtivasNoMes_deveTrazerAsRendasQueValemNoMes() {
      LocalDate dezembro = LocalDate.of(2026, 12, 1);
      renda(idA, "1000.00", dezembro, dezembro);
      renda(idA, "2000.00", LocalDate.of(2025, 3, 1), null);
      renda(idA, "300.25", LocalDate.of(2026, 10, 1), dezembro);
      renda(idA, "999.00", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 11, 1));
      renda(idA, "888.00", LocalDate.of(2027, 1, 1), null);
      renda(idB, "777.00", dezembro, null);

      assertThat(repository.findAtivasNoMes(dezembro, idA))
            .extracting(renda -> renda.getValorLiquido().toPlainString())
            .containsExactlyInAnyOrder("1000.00", "2000.00", "300.25");
   }

   @Test
   void findAtivasNoMes_semRendaValendo_deveRetornarVazio() {
      renda(idA, "999.00", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 1));

      assertThat(repository.findAtivasNoMes(LocalDate.of(2026, 12, 1), idA)).isEmpty();
   }
}
