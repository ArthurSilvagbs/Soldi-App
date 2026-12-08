import { Numero } from "./animacao";
import { MESES, reais } from "./formatar";
import type { DespesaPorCategoria, EvolucaoMensal } from "./tipos";

export const CARTAO = "rounded-2xl bg-(--cartao) shadow-[0_6px_20px_-12px_rgb(15_23_42/0.25)]";

const porcento = (n: number) => `${n.toFixed(0)}%`;

type Indicador = { rotulo: string; valor: number; formatar: (n: number) => string; variacao: string; subiu: boolean; bom: boolean };

function montarIndicadores(evolucaoMensal: EvolucaoMensal[]): Indicador[] {
  const [anterior, atual] = evolucaoMensal.slice(-2);
  const comparar = (rotulo: string, agora: number, antes: number, subirEhBom: boolean): Indicador => {
    const subiu = agora >= antes;
    const percentual = Math.abs((agora - antes) / antes) * 100;
    return {
      rotulo,
      valor: agora,
      formatar: reais,
      variacao: `${percentual.toFixed(1).replace(".", ",")}%`,
      subiu,
      bom: subiu === subirEhBom,
    };
  };

  const peso = (atual.despesas / atual.receitas) * 100;
  const pesoAntes = (anterior.despesas / anterior.receitas) * 100;

  return [
    comparar("Renda", atual.receitas, anterior.receitas, true),
    comparar("Gastos", atual.despesas, anterior.despesas, false),
    comparar("Saldo", atual.saldo, anterior.saldo, true),
    {
      rotulo: "Renda comprometida",
      valor: peso,
      formatar: porcento,
      variacao: `${Math.abs(peso - pesoAntes).toFixed(0)} pt`,
      subiu: peso >= pesoAntes,
      bom: peso <= pesoAntes,
    },
  ];
}

export function Indicadores({ evolucaoMensal }: { evolucaoMensal: EvolucaoMensal[] }) {
  if (evolucaoMensal.length < 2) return null;

  const mesAnterior = MESES[evolucaoMensal.length - 2];

  return (
    <dl className={`${CARTAO} surgir grid grid-cols-2 gap-y-5 py-5 lg:grid-cols-4 lg:divide-x lg:divide-(--linha)`}>
      {montarIndicadores(evolucaoMensal).map(({ rotulo, valor, formatar, variacao, subiu, bom }) => (
        <div key={rotulo} className="px-6">
          <dt className="text-[13px] text-(--apagado)">{rotulo}</dt>
          <dd className="mt-1 flex flex-wrap items-baseline gap-x-2">
            <span className="text-xl font-semibold tracking-tight">
              <Numero valor={valor} formatar={formatar} />
            </span>
            <span
              className={`text-xs ${bom ? "text-(--bom)" : "text-(--ruim)"}`}
              title={`Comparado com ${mesAnterior}`}
            >
              {subiu ? "↑" : "↓"} {variacao}
            </span>
          </dd>
        </div>
      ))}
    </dl>
  );
}

export function Categorias({ despesasPorCategoria }: { despesasPorCategoria: DespesaPorCategoria[] }) {
  const total = despesasPorCategoria.reduce((soma, item) => soma + item.total, 0);

  return (
    <section className={`${CARTAO} surgir p-5`} style={{ animationDelay: "120ms" }} aria-labelledby="titulo-categorias">
      <h2 id="titulo-categorias" className="font-semibold">
        Por categoria
      </h2>
      <div className="mt-4 rounded-xl bg-(--suave) p-4">
        <p className="text-[13px] text-(--apagado)">Gasto no mês</p>
        <p className="mt-1 text-xl font-semibold tracking-tight">
          <Numero valor={total} formatar={reais} />
        </p>
      </div>
      <ul className="mt-2 divide-y divide-(--linha)">
        {despesasPorCategoria.map(({ idCategoria, nomeCategoria, total: valor }, i) => (
          <li key={idCategoria} className="py-3 text-[13px]">
            <div className="flex justify-between gap-3">
              <span className="text-(--apagado)">{nomeCategoria}</span>
              <span className="font-semibold">{reais(valor)}</span>
            </div>
            <div className="mt-2 h-1.5 rounded-full bg-(--suave)">
              <div
                className="crescer h-full rounded-full bg-(--destaque)"
                style={{ width: `${total === 0 ? 0 : (valor / total) * 100}%`, animationDelay: `${250 + i * 90}ms` }}
              />
            </div>
          </li>
        ))}
      </ul>
    </section>
  );
}
