// Dados inventados, só para ver o dashboard preenchido.
// Os nomes dos campos são os mesmos das respostas da API, para a troca por fetch ser direta.

export const categorias = [
  { idCategoria: "moradia", nome: "Moradia" },
  { idCategoria: "mercado", nome: "Mercado" },
  { idCategoria: "transporte", nome: "Transporte" },
  { idCategoria: "estudos", nome: "Estudos" },
  { idCategoria: "lazer", nome: "Lazer" },
];

export const gastos = [
  { idGasto: "1", idCategoria: "mercado", descricao: "Compra da semana", valor: 286.4, data: "2026-12-07" },
  { idGasto: "2", idCategoria: "lazer", descricao: "Cinema", valor: 64, data: "2026-12-06" },
  { idGasto: "3", idCategoria: "transporte", descricao: "Combustível", valor: 210, data: "2026-12-05" },
  { idGasto: "4", idCategoria: "moradia", descricao: "Aluguel", valor: 1450, data: "2026-12-05" },
  { idGasto: "5", idCategoria: "estudos", descricao: "Curso de Java", valor: 129.9, data: "2026-12-03" },
  { idGasto: "6", idCategoria: "moradia", descricao: "Conta de luz", valor: 168.3, data: "2026-12-02" },
  { idGasto: "7", idCategoria: "mercado", descricao: "Padaria", valor: 38.5, data: "2026-12-01" },
];

export const rendas = [
  { idRenda: "1", nome: "Salário", descricao: "Líquido de dezembro", valorLiquido: 4800, mesReferencia: "2026-12-01" },
  { idRenda: "2", nome: "Freelance", descricao: "Site para cliente", valorLiquido: 900, mesReferencia: "2026-12-01" },
];

const somar = (valores: number[]) => valores.reduce((total, valor) => total + valor, 0);

const totalReceitas = somar(rendas.map((renda) => renda.valorLiquido));
const totalDespesas = somar(gastos.map((gasto) => gasto.valor));

// Janeiro a novembro: [receitas, despesas]. Dezembro sai das listas acima.
const mesesAnteriores = [
  [4300, 3520], [4300, 3180], [4650, 3710], [4300, 3340], [4800, 3900], [4800, 3420],
  [5100, 4260], [4800, 3550], [4800, 3280], [5400, 3620], [4800, 3145],
];

export const evolucaoMensal = [...mesesAnteriores, [totalReceitas, totalDespesas]].map(
  ([receitas, despesas], indice) => ({
    mes: indice + 1,
    receitas,
    despesas,
    saldo: receitas - despesas,
  }),
);

export const despesasPorCategoria = categorias
  .map(({ idCategoria, nome }) => ({
    idCategoria,
    nomeCategoria: nome,
    total: somar(gastos.filter((gasto) => gasto.idCategoria === idCategoria).map((gasto) => gasto.valor)),
  }))
  .sort((a, b) => b.total - a.total);
