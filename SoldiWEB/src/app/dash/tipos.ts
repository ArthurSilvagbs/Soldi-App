// Os nomes dos campos são os mesmos das respostas da API, para o fetch ser direto.

export type Categoria = { idCategoria: string; nome: string };

export type Gasto = { idGasto: string; idCategoria: string; descricao: string; valor: number; data: string };

export type Renda = { idRenda: string; nome: string; descricao: string; valorLiquido: number; mesReferencia: string };

export type EvolucaoMensal = { mes: number; receitas: number; despesas: number; saldo: number };

export type DespesaPorCategoria = { idCategoria: string; nomeCategoria: string; total: number };
