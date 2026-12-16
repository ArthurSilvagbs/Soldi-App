package com.github.ArthurSilvagbs.SoldiAPI.cartao;

import com.github.ArthurSilvagbs.SoldiAPI.IntegrationTestBase;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CompraNoCartaoIntegrationTest extends IntegrationTestBase {

   private static final int ANO = LocalDate.now().getYear() + 1;

   private String auth;
   private String idCategoria;

   @BeforeEach
   void prepararUsuarioECategoria() throws Exception {
      auth = autenticar("arthur@email.com");
      String body = mvc.perform(post("/categoria")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"nome":"Eletrônicos"}
               """))
         .andExpect(status().isCreated())
         .andReturn().getResponse().getContentAsString();
      idCategoria = JsonPath.read(body, "$.idCategoria");
   }

   private String criarCartao(String limite, int diaFechamento, int diaVencimento) throws Exception {
      String body = mvc.perform(post("/cartao")
            .header("Authorization", auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
               {"nome":"Nubank","limite":%s,"diaFechamento":%d,"diaVencimento":%d,"cor":"#534AB7"}
               """.formatted(limite, diaFechamento, diaVencimento)))
         .andExpect(status().isCreated())
         .andReturn().getResponse().getContentAsString();
      return JsonPath.read(body, "$.idCartao");
   }

   private ResultActions comprar(String idCartao, String valor, int parcelas, LocalDate data) throws Exception {
      return mvc.perform(post("/fatura/compra")
         .header("Authorization", auth)
         .contentType(MediaType.APPLICATION_JSON)
         .content("""
            {"idCategoria":"%s","idCartao":"%s","descricao":"Compra","valor":%s,"parcelas":%d,"dataCompra":"%s"}
            """.formatted(idCategoria, idCartao, valor, parcelas, data)));
   }

   private ResultActions buscarFaturas(String idCartao) throws Exception {
      return mvc.perform(get("/fatura/cartao/" + idCartao).header("Authorization", auth))
         .andExpect(status().isOk());
   }

   private void verificarSemFaturas(String idCartao) throws Exception {
      buscarFaturas(idCartao).andExpect(jsonPath("$.length()").value(0));
   }

   private void verificarFatura(String idCartao, int posicao, LocalDate vencimento, double total) throws Exception {
      buscarFaturas(idCartao)
         .andExpect(jsonPath("$[%d].dataVencimento".formatted(posicao)).value(vencimento.toString()))
         .andExpect(jsonPath("$[%d].total".formatted(posicao)).value(total));
   }

   private String idDaPrimeiraFatura(String idCartao) throws Exception {
      String body = buscarFaturas(idCartao).andReturn().getResponse().getContentAsString();
      return JsonPath.read(body, "$[0].idFatura");
   }

   private ResultActions pagar(String idFatura) throws Exception {
      return mvc.perform(post("/fatura/" + idFatura + "/pagar").header("Authorization", auth));
   }

   private String comprarERetornarId(String idCartao, String valor, int parcelas, LocalDate data) throws Exception {
      String body = comprar(idCartao, valor, parcelas, data)
         .andExpect(status().isCreated())
         .andReturn().getResponse().getContentAsString();
      return JsonPath.read(body, "$[0].idCompra");
   }

   private ResultActions excluirCompra(String idCompra) throws Exception {
      return mvc.perform(delete("/fatura/compra/" + idCompra).header("Authorization", auth));
   }

   private ResultActions buscarGastosDoMes(LocalDate data) throws Exception {
      return mvc.perform(get("/relatorio/despesas-por-categoria")
            .param("mes", String.valueOf(data.getMonthValue()))
            .param("ano", String.valueOf(data.getYear()))
            .header("Authorization", auth))
         .andExpect(status().isOk());
   }

   private void verificarMesSemGastos(LocalDate data) throws Exception {
      buscarGastosDoMes(data).andExpect(jsonPath("$.length()").value(0));
   }

   @Test
   void cadastrarCartao_deveSerEncontradoNaBusca() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);

      mvc.perform(get("/cartao/" + idCartao).header("Authorization", auth))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.nome").value("Nubank"))
         .andExpect(jsonPath("$.limite").value(1000.00))
         .andExpect(jsonPath("$.diaFechamento").value(3))
         .andExpect(jsonPath("$.diaVencimento").value(10));
   }

   @Test
   void compraEm3x_deveAparecerNasFaturasDosTresMesesSeguintes() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);

      comprar(idCartao, "900.00", 3, LocalDate.of(ANO, 1, 15))
         .andExpect(status().isCreated())
         .andExpect(jsonPath("$.length()").value(3));

      buscarFaturas(idCartao).andExpect(jsonPath("$.length()").value(3));
      verificarFatura(idCartao, 0, LocalDate.of(ANO, 2, 10), 300.00);
      verificarFatura(idCartao, 1, LocalDate.of(ANO, 3, 10), 300.00);
      verificarFatura(idCartao, 2, LocalDate.of(ANO, 4, 10), 300.00);
   }

   @Test
   void compraEm3x_comDivisaoInexata_deveDeixarOsCentavosNaPrimeiraParcela() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);

      comprar(idCartao, "100.00", 3, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());

      verificarFatura(idCartao, 0, LocalDate.of(ANO, 2, 10), 33.34);
      verificarFatura(idCartao, 1, LocalDate.of(ANO, 3, 10), 33.33);
      verificarFatura(idCartao, 2, LocalDate.of(ANO, 4, 10), 33.33);
   }

   @Test
   void compraNaoPaga_naoDeveAparecerNosGastos() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);

      comprar(idCartao, "900.00", 3, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());

      verificarMesSemGastos(LocalDate.now());
      for (int mes = 1; mes <= 4; mes++) {
         verificarMesSemGastos(LocalDate.of(ANO, mes, 1));
      }
   }

   @Test
   void pagarFatura_deveRegistrarSomenteAParcelaPagaComoGasto() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);
      comprar(idCartao, "900.00", 3, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());

      pagar(idDaPrimeiraFatura(idCartao))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.paga").value(true))
         .andExpect(jsonPath("$.dataPagamento").value(LocalDate.now().toString()));

      buscarGastosDoMes(LocalDate.now())
         .andExpect(jsonPath("$.length()").value(1))
         .andExpect(jsonPath("$[0].total").value(300.00));
      buscarFaturas(idCartao)
         .andExpect(jsonPath("$[0].paga").value(true))
         .andExpect(jsonPath("$[1].paga").value(false))
         .andExpect(jsonPath("$[2].paga").value(false));
   }

   @Test
   void pagarFaturaDuasVezes_deveRetornar409ENaoDuplicarOGasto() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);
      comprar(idCartao, "100.00", 1, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());
      String idFatura = idDaPrimeiraFatura(idCartao);
      pagar(idFatura).andExpect(status().isOk());

      pagar(idFatura)
         .andExpect(status().isConflict())
         .andExpect(jsonPath("$.message").value("Esta fatura já foi paga."));

      buscarGastosDoMes(LocalDate.now()).andExpect(jsonPath("$[0].total").value(100.00));
   }

   @Test
   void pagarFaturaAoMesmoTempo_deveRegistrarOGastoUmaVez() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);
      comprar(idCartao, "100.00", 1, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());
      String idFatura = idDaPrimeiraFatura(idCartao);
      Callable<Integer> pagamento = () -> pagar(idFatura).andReturn().getResponse().getStatus();
      List<Integer> respostas = new ArrayList<>();

      try (ExecutorService executor = Executors.newFixedThreadPool(5)) {
         for (Future<Integer> resposta : executor.invokeAll(Collections.nCopies(5, pagamento))) {
            respostas.add(resposta.get());
         }
      }

      assertThat(respostas).containsExactlyInAnyOrder(200, 409, 409, 409, 409);
      buscarGastosDoMes(LocalDate.now()).andExpect(jsonPath("$[0].total").value(100.00));
   }

   @ParameterizedTest(name = "fecha dia {0}, vence dia {1}, compra em {3}/{2}: vence em {5}/{4}")
   @CsvSource({
      "3, 10, 3, 3, 3, 10",
      "3, 10, 3, 4, 4, 10",
      "25, 5, 3, 25, 4, 5",
      "25, 5, 3, 26, 5, 5",
      "20, 31, 4, 10, 4, 30",
      "31, 10, 2, 28, 3, 10"
   })
   void compraAVista_deveCairNaFaturaCorreta(
      int diaFechamento, int diaVencimento, int mesCompra, int diaCompra, int mesEsperado, int diaEsperado
   ) throws Exception {
      String idCartao = criarCartao("1000.00", diaFechamento, diaVencimento);

      comprar(idCartao, "100.00", 1, LocalDate.of(ANO, mesCompra, diaCompra)).andExpect(status().isCreated());

      buscarFaturas(idCartao).andExpect(jsonPath("$.length()").value(1));
      verificarFatura(idCartao, 0, LocalDate.of(ANO, mesEsperado, diaEsperado), 100.00);
   }

   @Test
   void compraAcimaDoLimite_deveRetornar409ENaoSalvarNada() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);

      comprar(idCartao, "1000.01", 1, LocalDate.of(ANO, 1, 15))
         .andExpect(status().isConflict())
         .andExpect(jsonPath("$.message").value("Limite do cartão insuficiente."));

      verificarSemFaturas(idCartao);
   }

   @Test
   void compraParcelada_deveCompararOValorTotalComOLimite() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);

      comprar(idCartao, "1200.00", 3, LocalDate.of(ANO, 1, 15)).andExpect(status().isConflict());

      verificarSemFaturas(idCartao);
   }

   @Test
   void parcelasFuturas_devemComprometerOLimiteDasProximasCompras() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);
      comprar(idCartao, "900.00", 3, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());

      comprar(idCartao, "100.01", 1, LocalDate.of(ANO, 1, 16)).andExpect(status().isConflict());
      comprar(idCartao, "100.00", 1, LocalDate.of(ANO, 1, 16)).andExpect(status().isCreated());

      verificarFatura(idCartao, 0, LocalDate.of(ANO, 2, 10), 400.00);
   }

   @Test
   void pagarFatura_deveLiberarSomenteOLimiteDaParcelaPaga() throws Exception {
      String idCartao = criarCartao("900.00", 3, 10);
      comprar(idCartao, "900.00", 3, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());
      pagar(idDaPrimeiraFatura(idCartao)).andExpect(status().isOk());

      comprar(idCartao, "300.01", 1, LocalDate.of(ANO, 2, 15)).andExpect(status().isConflict());
      comprar(idCartao, "300.00", 1, LocalDate.of(ANO, 2, 15)).andExpect(status().isCreated());
   }

   @Test
   void excluirCompra_deveRemoverTodasAsParcelasELiberarOLimite() throws Exception {
      String idCartao = criarCartao("900.00", 3, 10);
      String idCompra = comprarERetornarId(idCartao, "900.00", 3, LocalDate.of(ANO, 1, 15));

      excluirCompra(idCompra).andExpect(status().isNoContent());

      verificarSemFaturas(idCartao);
      comprar(idCartao, "900.00", 1, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());
   }

   @Test
   void excluirCompra_deveManterAsOutrasComprasDaFatura() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);
      String idCompra = comprarERetornarId(idCartao, "900.00", 3, LocalDate.of(ANO, 1, 15));
      comprar(idCartao, "50.00", 1, LocalDate.of(ANO, 1, 16)).andExpect(status().isCreated());

      excluirCompra(idCompra).andExpect(status().isNoContent());

      buscarFaturas(idCartao)
         .andExpect(jsonPath("$.length()").value(1))
         .andExpect(jsonPath("$[0].itens.length()").value(1));
      verificarFatura(idCartao, 0, LocalDate.of(ANO, 2, 10), 50.00);
   }

   @Test
   void excluirCompra_comParcelaPaga_deveRetornar409EManterTudo() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);
      String idCompra = comprarERetornarId(idCartao, "900.00", 3, LocalDate.of(ANO, 1, 15));
      pagar(idDaPrimeiraFatura(idCartao)).andExpect(status().isOk());

      excluirCompra(idCompra)
         .andExpect(status().isConflict())
         .andExpect(jsonPath("$.message").value("A compra possui parcela paga e não pode ser excluída."));

      buscarFaturas(idCartao).andExpect(jsonPath("$.length()").value(3));
   }

   @Test
   void excluirCompra_inexistenteOuDeOutroUsuario_deveRetornar404() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);
      String idCompra = comprarERetornarId(idCartao, "100.00", 1, LocalDate.of(ANO, 1, 15));
      String authDono = auth;

      excluirCompra(UUID.randomUUID().toString()).andExpect(status().isNotFound());
      auth = autenticar("outro@email.com");
      excluirCompra(idCompra).andExpect(status().isNotFound());

      auth = authDono;
      buscarFaturas(idCartao).andExpect(jsonPath("$.length()").value(1));
   }

   @Test
   void limite_deveSerSeparadoPorCartao() throws Exception {
      String idCartaoCheio = criarCartao("1000.00", 3, 10);
      String idCartaoLivre = criarCartao("1000.00", 3, 10);
      comprar(idCartaoCheio, "1000.00", 1, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());

      comprar(idCartaoCheio, "1.00", 1, LocalDate.of(ANO, 1, 15)).andExpect(status().isConflict());
      comprar(idCartaoLivre, "1000.00", 1, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());
   }

   @Test
   void faturaDeOutroUsuario_deveRetornar404() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);
      comprar(idCartao, "100.00", 1, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());
      String idFatura = idDaPrimeiraFatura(idCartao);

      auth = autenticar("outro@email.com");

      mvc.perform(get("/fatura/" + idFatura).header("Authorization", auth)).andExpect(status().isNotFound());
      mvc.perform(get("/fatura/cartao/" + idCartao).header("Authorization", auth)).andExpect(status().isNotFound());
      pagar(idFatura).andExpect(status().isNotFound());
   }

   @Test
   void compraComDadosInvalidos_deveRetornar400() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);

      comprar(idCartao, "100.00", 0, LocalDate.of(ANO, 1, 15)).andExpect(status().isBadRequest());
      comprar(idCartao, "0.02", 3, LocalDate.of(ANO, 1, 15)).andExpect(status().isBadRequest());
   }

   @Test
   void cartaoECategoriaComFatura_naoDevemSerExcluidos() throws Exception {
      String idCartao = criarCartao("1000.00", 3, 10);
      comprar(idCartao, "100.00", 1, LocalDate.of(ANO, 1, 15)).andExpect(status().isCreated());

      mvc.perform(delete("/cartao/" + idCartao).header("Authorization", auth)).andExpect(status().isConflict());
      mvc.perform(delete("/categoria/" + idCategoria).header("Authorization", auth)).andExpect(status().isConflict());
   }
}
