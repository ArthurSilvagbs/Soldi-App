import type { ReactNode } from "react";

export type Coluna<T> = { titulo: string; valor: (item: T) => ReactNode };

type Props<T> = {
  colunas: Coluna<T>[];
  itens: T[];
  chave: (item: T) => string;
  /** Botões da linha; ficam na primeira coluna, antes dos dados. */
  acoes: (item: T) => ReactNode;
};

/** Listagem no estilo planilha: um cabeçalho com os nomes das colunas e um item por linha. */
export function Tabela<T>({ colunas, itens, chave, acoes }: Props<T>) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full text-left text-sm whitespace-nowrap">
        <thead>
          <tr className="border-b-2 border-(--linha) text-[13px]">
            <th className="w-px px-2 py-3">
              <span className="sr-only">Ações</span>
            </th>
            {colunas.map((coluna) => (
              <th key={coluna.titulo} className="px-4 py-3 font-semibold">
                {coluna.titulo}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {itens.map((item) => (
            <tr key={chave(item)} className="border-b border-(--linha) last:border-0 hover:bg-(--suave)">
              <td className="px-2 py-1.5">
                <div className="flex gap-1">{acoes(item)}</div>
              </td>
              {colunas.map((coluna) => (
                <td key={coluna.titulo} className="px-4 py-1.5">
                  {coluna.valor(item)}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
