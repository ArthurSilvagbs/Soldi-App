export type Pagina<T> = { itens: T[]; pagina: number; totalPaginas: number; totalItens: number };

export const TAMANHOS_DE_PAGINA = [10, 20, 50] as const;

export const TAMANHO_PADRAO = 20;

type PaginaDaApi<T> = { content: T[]; number: number; totalPages: number; totalElements: number };

/** A API conta as páginas a partir de 0 na resposta; aqui elas começam em 1, como no pedido. */
export function paginaDaApi<T>(corpo: PaginaDaApi<T>): Pagina<T> {
  return {
    itens: corpo.content,
    pagina: corpo.number + 1,
    totalPaginas: corpo.totalPages,
    totalItens: corpo.totalElements,
  };
}

/** Lista que a API devolve inteira (como as categorias), no mesmo formato das páginas. */
export function paginaUnica<T>(itens: T[]): Pagina<T> {
  return { itens, pagina: 1, totalPaginas: 1, totalItens: itens.length };
}
