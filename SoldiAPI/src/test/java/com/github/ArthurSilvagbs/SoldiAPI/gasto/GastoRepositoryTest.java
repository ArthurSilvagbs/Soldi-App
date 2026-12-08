package com.github.ArthurSilvagbs.SoldiAPI.gasto;

import com.github.ArthurSilvagbs.SoldiAPI.TestcontainersConfiguration;
import com.github.ArthurSilvagbs.SoldiAPI.categoria.Categoria;
import com.github.ArthurSilvagbs.SoldiAPI.categoria.CategoriaRepository;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoTotalPorCategoriaDTO;
import com.github.ArthurSilvagbs.SoldiAPI.gasto.dtos.GastoTotalPorMesDTO;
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
class GastoRepositoryTest {

   @Autowired
   private GastoRepository repository;

   @Autowired
   private CategoriaRepository categoriaRepository;

   @Autowired
   private UserRepository userRepository;

   private UUID idA;
   private UUID idB;
   private UUID categoriaA;
   private UUID categoriaB;

   @BeforeEach
   void prepararUsuariosECategorias() {
      repository.deleteAll();
      categoriaRepository.deleteAll();
      userRepository.deleteAll();
      idA = userRepository.saveAndFlush(new User("A", "a@email.com", "hash", Role.USER)).getIdUser();
      idB = userRepository.saveAndFlush(new User("B", "b@email.com", "hash", Role.USER)).getIdUser();
      categoriaA = categoriaRepository.saveAndFlush(new Categoria(idA, "Mercado")).getIdCategoria();
      categoriaB = categoriaRepository.saveAndFlush(new Categoria(idB, "Transporte")).getIdCategoria();
   }

   private Gasto novoGasto(UUID idUser, UUID idCategoria, String descricao, BigDecimal valor, LocalDate data) {
      return repository.saveAndFlush(new Gasto(idUser, idCategoria, descricao, valor, data));
   }

   @Test
   void findByIdGastoAndIdUser_deveRetornarSoParaODono() {
      Gasto gasto = novoGasto(idA, categoriaA, "Mercado", new BigDecimal("150.00"), LocalDate.of(2026, 1, 10));

      assertThat(repository.findByIdGastoAndIdUser(gasto.getIdGasto(), idA)).isPresent();
      assertThat(repository.findByIdGastoAndIdUser(gasto.getIdGasto(), idB)).isEmpty();
      assertThat(repository.findByIdGastoAndIdUser(UUID.randomUUID(), idA)).isEmpty();
   }

   @Test
   void findByIdUser_deveListarSomenteDoUsuarioOrdenadoPorDataECreatedAtDesc() {
      novoGasto(idA, categoriaA, "Mais antigo", new BigDecimal("10.00"), LocalDate.of(2026, 1, 1));
      novoGasto(idA, categoriaA, "Mais novo", new BigDecimal("20.00"), LocalDate.of(2026, 1, 20));
      novoGasto(idB, categoriaB, "De outro usuario", new BigDecimal("30.00"), LocalDate.of(2026, 1, 15));

      var pagina = repository.findByIdUser(idA, PageRequest.of(0, 20, Sort.by("data").descending()));

      assertThat(pagina.getContent()).extracting(Gasto::getDescricao)
         .containsExactly("Mais novo", "Mais antigo");
      assertThat(repository.findByIdUser(UUID.randomUUID(), PageRequest.of(0, 20)).getContent()).isEmpty();
   }

   @Test
   void findByIdUser_mesmaData_deveDesempatarPorCreatedAtDesc() {
      novoGasto(idA, categoriaA, "Inserido primeiro", new BigDecimal("10.00"), LocalDate.of(2026, 1, 10));
      novoGasto(idA, categoriaA, "Inserido depois", new BigDecimal("20.00"), LocalDate.of(2026, 1, 10));

      var pagina = repository.findByIdUser(idA, PageRequest.of(0, 20, Sort.by("data").descending()));

      assertThat(pagina.getContent()).extracting(Gasto::getDescricao)
         .containsExactly("Inserido depois", "Inserido primeiro");
   }

   @Test
   void findByValorAndIdUser_deveFiltrarPorUsuarioEValor() {
      BigDecimal valor = new BigDecimal("150.00");
      novoGasto(idA, categoriaA, "Mercado", valor, LocalDate.of(2026, 1, 10));
      novoGasto(idA, categoriaA, "Outro valor", new BigDecimal("50.00"), LocalDate.of(2026, 1, 11));
      novoGasto(idB, categoriaB, "Mesmo valor outro usuario", valor, LocalDate.of(2026, 1, 12));

      var pagina = repository.findByValorAndIdUser(valor, idA, PageRequest.of(0, 20));

      assertThat(pagina.getContent()).extracting(Gasto::getDescricao).containsExactly("Mercado");
   }

   @Test
   void findByIdUserNoPeriodo_deveFiltrarPorUsuarioEIntervaloDeDatas() {
      novoGasto(idA, categoriaA, "Dentro do periodo", new BigDecimal("10.00"), LocalDate.of(2026, 1, 15));
      novoGasto(idA, categoriaA, "Fora do periodo", new BigDecimal("20.00"), LocalDate.of(2026, 2, 1));
      novoGasto(idB, categoriaB, "Outro usuario dentro do periodo", new BigDecimal("30.00"), LocalDate.of(2026, 1, 15));

      var lista = repository.findByIdUserNoPeriodo(idA, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1));

      assertThat(lista).extracting(Gasto::getDescricao).containsExactly("Dentro do periodo");
   }

   @Test
   void findByIdCategoriaAndIdUser_deveFiltrarPorUsuarioECategoria() {
      novoGasto(idA, categoriaA, "Mercado", new BigDecimal("10.00"), LocalDate.of(2026, 1, 10));
      novoGasto(idB, categoriaB, "Transporte", new BigDecimal("20.00"), LocalDate.of(2026, 1, 10));

      var pagina = repository.findByIdCategoriaAndIdUser(categoriaA, idA, PageRequest.of(0, 20));
      var paginaDeOutroUsuario = repository.findByIdCategoriaAndIdUser(categoriaA, idB, PageRequest.of(0, 20));

      assertThat(pagina.getContent()).extracting(Gasto::getDescricao).containsExactly("Mercado");
      assertThat(paginaDeOutroUsuario.getContent()).isEmpty();
   }

   @Test
   void sumGastoDoMesAtualByIdUser_deveSomarSomenteGastosDoUsuarioDentroDoPeriodo() {
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      novoGasto(idA, categoriaA, "Primeiro dia", new BigDecimal("100.00"), LocalDate.of(2026, 12, 1));
      novoGasto(idA, categoriaA, "Ultimo dia", new BigDecimal("50.50"), LocalDate.of(2026, 12, 31));
      novoGasto(idA, categoriaA, "Mes anterior", new BigDecimal("999.00"), LocalDate.of(2026, 11, 30));
      novoGasto(idA, categoriaA, "Mes seguinte (limite exclusivo)", new BigDecimal("888.00"), LocalDate.of(2027, 1, 1));
      novoGasto(idB, categoriaB, "Outro usuario", new BigDecimal("777.00"), LocalDate.of(2026, 12, 15));

      BigDecimal total = repository.sumGastoDoMesAtualByIdUser(inicio, fim, idA);

      assertThat(total).isEqualByComparingTo("150.50");
   }

   @Test
   void sumGastoDoMesAtualByIdUser_semGastosNoPeriodo_deveRetornarZero() {
      novoGasto(idA, categoriaA, "Outro mes", new BigDecimal("10.00"), LocalDate.of(2026, 11, 10));

      BigDecimal total = repository.sumGastoDoMesAtualByIdUser(
         LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1), idA);

      assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
   }

   @Test
   void totalPorCategoriaNoPeriodo_deveAgruparPorCategoriaDoUsuarioOrdenadoPeloMaiorTotal() {
      UUID categoriaLazer = categoriaRepository.saveAndFlush(new Categoria(idA, "Lazer")).getIdCategoria();
      LocalDate inicio = LocalDate.of(2026, 12, 1);
      LocalDate fim = LocalDate.of(2027, 1, 1);
      novoGasto(idA, categoriaA, "Mercado 1", new BigDecimal("100.00"), LocalDate.of(2026, 12, 1));
      novoGasto(idA, categoriaA, "Mercado 2", new BigDecimal("50.50"), LocalDate.of(2026, 12, 31));
      novoGasto(idA, categoriaLazer, "Cinema", new BigDecimal("200.00"), LocalDate.of(2026, 12, 10));
      novoGasto(idA, categoriaA, "Mes anterior", new BigDecimal("999.00"), LocalDate.of(2026, 11, 30));
      novoGasto(idA, categoriaA, "Mes seguinte (limite exclusivo)", new BigDecimal("888.00"), LocalDate.of(2027, 1, 1));
      novoGasto(idB, categoriaB, "Outro usuario", new BigDecimal("777.00"), LocalDate.of(2026, 12, 15));

      var totais = repository.totalPorCategoriaNoPeriodo(inicio, fim, idA);

      assertThat(totais).extracting(GastoTotalPorCategoriaDTO::nomeCategoria)
         .containsExactly("Lazer", "Mercado");
      assertThat(totais).extracting(GastoTotalPorCategoriaDTO::idCategoria)
         .containsExactly(categoriaLazer, categoriaA);
      assertThat(totais.get(0).total()).isEqualByComparingTo("200.00");
      assertThat(totais.get(1).total()).isEqualByComparingTo("150.50");
   }

   @Test
   void totalPorCategoriaNoPeriodo_semGastosNoPeriodo_deveRetornarListaVazia() {
      novoGasto(idA, categoriaA, "Outro mes", new BigDecimal("10.00"), LocalDate.of(2026, 11, 10));

      var totais = repository.totalPorCategoriaNoPeriodo(
         LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1), idA);

      assertThat(totais).isEmpty();
   }

   @Test
   void totalPorMesNoPeriodo_deveSomarPorMesSomenteDoUsuarioDentroDoPeriodo() {
      novoGasto(idA, categoriaA, "Jan 1", new BigDecimal("100.00"), LocalDate.of(2026, 1, 5));
      novoGasto(idA, categoriaA, "Jan 2", new BigDecimal("50.50"), LocalDate.of(2026, 1, 31));
      novoGasto(idA, categoriaA, "Dez", new BigDecimal("200.00"), LocalDate.of(2026, 12, 31));
      novoGasto(idA, categoriaA, "Ano anterior", new BigDecimal("999.00"), LocalDate.of(2025, 12, 31));
      novoGasto(idA, categoriaA, "Ano seguinte (limite exclusivo)", new BigDecimal("888.00"), LocalDate.of(2027, 1, 1));
      novoGasto(idB, categoriaB, "Outro usuario", new BigDecimal("777.00"), LocalDate.of(2026, 1, 10));

      var totais = repository.totalPorMesNoPeriodo(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1), idA);

      Map<Integer, BigDecimal> porMes = totais.stream()
         .collect(Collectors.toMap(GastoTotalPorMesDTO::mes, GastoTotalPorMesDTO::total));
      assertThat(porMes).containsOnlyKeys(1, 12);
      assertThat(porMes.get(1)).isEqualByComparingTo("150.50");
      assertThat(porMes.get(12)).isEqualByComparingTo("200.00");
   }

   @Test
   void totalPorMesNoPeriodo_semGastosNoPeriodo_deveRetornarListaVazia() {
      novoGasto(idA, categoriaA, "Ano anterior", new BigDecimal("10.00"), LocalDate.of(2025, 6, 10));

      var totais = repository.totalPorMesNoPeriodo(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1), idA);

      assertThat(totais).isEmpty();
   }

   @Test
   void existsByIdCategoriaAndIdUser_deveConsiderarSomenteOUsuarioInformado() {
      novoGasto(idA, categoriaA, "Mercado", new BigDecimal("10.00"), LocalDate.of(2026, 1, 10));

      assertThat(repository.existsByIdCategoriaAndIdUser(categoriaA, idA)).isTrue();
      assertThat(repository.existsByIdCategoriaAndIdUser(categoriaA, idB)).isFalse();
      assertThat(repository.existsByIdCategoriaAndIdUser(categoriaB, idA)).isFalse();
   }
}
