import { CARTAO } from "./cartoes";
import { reais } from "./formatar";
import type { DespesaPorCategoria } from "./tipos";

const CORES = ["var(--cat-1)", "var(--cat-2)", "var(--cat-3)", "var(--cat-4)", "var(--cat-5)"];
const COR_OUTRAS = "var(--cat-outras)";

export const maiorPrimeiro = (itens: DespesaPorCategoria[]) => itens.toSorted((a, b) => b.total - a.total);

/** A cor pertence à categoria (pela posição no ano), então não muda quando se troca o mês. */
export function coresDasCategorias(doAno: DespesaPorCategoria[]) {
  return new Map(maiorPrimeiro(doAno).slice(0, CORES.length).map((item, i) => [item.idCategoria, CORES[i]]));
}

const somar = (itens: { total: number }[]) => itens.reduce((soma, item) => soma + item.total, 0);
const porcento = (parte: number, todo: number) => (todo > 0 ? `${((parte / todo) * 100).toFixed(0)}%` : "0%");

type Props = { itens: DespesaPorCategoria[]; cores: Map<string, string>; periodo: string };

export function RoscaDoMes({ itens, cores, periodo }: Props) {
  const total = somar(itens);
  const coloridas = maiorPrimeiro(itens.filter((item) => cores.has(item.idCategoria)));
  const resto = somar(itens.filter((item) => !cores.has(item.idCategoria)));
  const fatias = [
    ...coloridas.map((item) => ({ id: item.idCategoria, nome: item.nomeCategoria, total: item.total, cor: cores.get(item.idCategoria)! })),
    ...(resto > 0 ? [{ id: "outras", nome: "Outras", total: resto, cor: COR_OUTRAS }] : []),
  ];
  // Folga entre as fatias, em % da volta.
  const folga = fatias.length > 1 ? 0.8 : 0;

  return (
    <section className={`${CARTAO} surgir rounded-3xl p-6`} style={{ animationDelay: "220ms" }} aria-labelledby="titulo-rosca">
      <h2 id="titulo-rosca" className="font-semibold">
        Gastos por categoria
      </h2>
      <p className="mt-1 text-[13px] text-(--apagado)">{periodo}</p>

      <div className="relative mx-auto mt-5 size-48">
        <svg viewBox="0 0 42 42" aria-hidden="true" className="aparecer size-full -rotate-90">
          <circle cx="21" cy="21" r="17" fill="none" stroke="var(--suave)" strokeWidth="5" />
          {fatias.map((fatia, i) => {
            const tamanho = (fatia.total / total) * 100;
            const antes = (somar(fatias.slice(0, i)) / total) * 100;
            return (
              <circle
                key={fatia.id}
                cx="21"
                cy="21"
                r="17"
                fill="none"
                stroke={fatia.cor}
                strokeWidth="5"
                pathLength={100}
                strokeDasharray={`${Math.max(tamanho - folga, 0.2)} 100`}
                strokeDashoffset={-antes}
              >
                <title>{`${fatia.nome}: ${reais(fatia.total)}`}</title>
              </circle>
            );
          })}
        </svg>
        <div className="pointer-events-none absolute inset-0 grid place-content-center text-center">
          <p className="text-xs text-(--apagado)">Total</p>
          <p className="text-lg font-semibold tracking-tight">{reais(total)}</p>
        </div>
      </div>

      {fatias.length === 0 ? (
        <p className="mt-5 text-center text-[13px] text-(--apagado)">Nenhum gasto neste mês.</p>
      ) : (
        <ul className="mt-5 space-y-2.5 text-[13px]">
          {fatias.map((fatia) => (
            <li key={fatia.id} className="flex items-center gap-2.5">
              <span className="size-2.5 shrink-0 rounded-full" style={{ background: fatia.cor }} />
              <span className="min-w-0 flex-1 truncate">{fatia.nome}</span>
              <span className="text-(--apagado)">{porcento(fatia.total, total)}</span>
              <span className="w-24 text-right font-semibold tabular-nums">{reais(fatia.total)}</span>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}

export function RankingDoAno({ itens, cores, periodo }: Props) {
  const ordenadas = maiorPrimeiro(itens);
  const total = somar(itens);
  const maior = ordenadas[0]?.total ?? 0;

  return (
    <section className={`${CARTAO} surgir rounded-3xl p-6`} style={{ animationDelay: "280ms" }} aria-labelledby="titulo-ranking">
      <div className="flex flex-wrap items-baseline justify-between gap-3">
        <div>
          <h2 id="titulo-ranking" className="font-semibold">
            Categorias no ano
          </h2>
          <p className="mt-1 text-[13px] text-(--apagado)">Categorias com maior gasto em {periodo}</p>
        </div>
        <p className="text-xl font-semibold tracking-tight">{reais(total)}</p>
      </div>

      {ordenadas.length === 0 ? (
        <p className="mt-6 text-[13px] text-(--apagado)">Nenhum gasto em {periodo}.</p>
      ) : (
        <ol className="mt-5 grid gap-x-10 gap-y-4 md:grid-cols-2">
          {ordenadas.map((item, i) => (
            <li key={item.idCategoria} className="text-[13px]">
              <div className="flex items-baseline gap-2">
                <span className="w-5 text-(--apagado) tabular-nums">{i + 1}</span>
                <span className="min-w-0 flex-1 truncate font-medium">{item.nomeCategoria}</span>
                <span className="text-(--apagado)">{porcento(item.total, total)}</span>
                <span className="w-24 text-right font-semibold tabular-nums">{reais(item.total)}</span>
              </div>
              <div className="mt-2 ml-7 h-2 rounded-full bg-(--suave)">
                <div
                  className="crescer h-full rounded-full"
                  style={{
                    width: `${(item.total / maior) * 100}%`,
                    background: cores.get(item.idCategoria) ?? COR_OUTRAS,
                    animationDelay: `${300 + i * 60}ms`,
                  }}
                />
              </div>
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}
