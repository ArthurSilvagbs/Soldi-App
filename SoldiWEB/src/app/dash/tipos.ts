// Os nomes dos campos são os mesmos das respostas da API, para o fetch ser direto.

export type Categoria = { idCategoria: string; nome: string };

export type Gasto = { idGasto: string; idCategoria: string; descricao: string; valor: number; data: string };

export type Renda = {
  idRenda: string;
  nome: string;
  descricao: string;
  valorLiquido: number;
  mesReferencia: string;
  mesFim: string | null;
  tipo: "GENERICA" | "CLT";
};

/** Detalhe da renda CLT. INSS, IRRF, desconto de vale-transporte e líquido são calculados pela API. */
export type RendaCLT = {
  idRenda: string;
  nome: string;
  descricao: string;
  mesReferencia: string;
  mesFim: string | null;
  salarioBruto: number;
  bonus: number;
  valeRefeicaoDia: number;
  valeTransporteDia: number;
  mesCalculo: string;
  diasUteis: number;
  valeRefeicaoNoMes: number;
  valeTransporteNoMes: number;
  valeRefeicaoAutomatico: number;
  valeTransporteAutomatico: number;
  ajusteValeRefeicao: number | null;
  ajusteValeTransporte: number | null;
  outraAjudaDeCusto: number;
  outrosDescontos: number;
  inss: number;
  irrf: number;
  descontoValeTransporte: number;
  valorLiquido: number;
};

export type Cartao = {
  idCartao: string;
  nome: string;
  limite: number;
  diaFechamento: number;
  diaVencimento: number;
  cor: string;
};

export type ItemFatura = {
  idItemFatura: string;
  idCompra: string;
  idCategoria: string;
  descricao: string;
  valor: number;
  dataCompra: string;
  numeroParcela: number;
  totalParcelas: number;
  assinatura: boolean;
};

export type Assinatura = {
  idAssinatura: string;
  idCategoria: string;
  descricao: string;
  valor: number;
  proximaCobranca: string;
};

export type Fatura = {
  idFatura: string;
  dataVencimento: string;
  paga: boolean;
  dataPagamento: string | null;
  total: number;
  itens: ItemFatura[];
};

export type EvolucaoMensal = { mes: number; receitas: number; despesas: number; saldo: number };

export type DespesaPorCategoria = { idCategoria: string; nomeCategoria: string; total: number };
