"use client";

import { useState } from "react";
import { CARTAO } from "./cartoes";
import { MESES, MESES_POR_EXTENSO, reais } from "./formatar";
import type { EvolucaoMensal } from "./tipos";

const SERIES = [
  { chave: "receitas", nome: "Renda", cor: "var(--renda)" },
  { chave: "despesas", nome: "Gastos", cor: "var(--gasto)" },
] as const;

const compacto = new Intl.NumberFormat("pt-BR", { notation: "compact", maximumFractionDigits: 1 });

/** Arredonda o topo do eixo para um número "redondo" (1, 2, 3, 4, 5, 6, 8 ou 10 vezes a potência de 10). */
function topoDoEixo(maior: number) {
  const base = 10 ** Math.floor(Math.log10(maior));
  return [1, 2, 3, 4, 5, 6, 8, 10].find((passo) => passo * base >= maior)! * base;
}

export function Evolucao({ meses, ano }: { meses: EvolucaoMensal[]; ano: number }) {
  const [emTabela, setEmTabela] = useState(false);
  const maior = Math.max(0, ...meses.flatMap((m) => [m.receitas, m.despesas]));
  const saldoDoAno = meses.reduce((soma, m) => soma + m.saldo, 0);

  return (
    <section className={`${CARTAO} surgir flex flex-col rounded-3xl p-6`} style={{ animationDelay: "160ms" }} aria-labelledby="titulo-evolucao">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h2 id="titulo-evolucao" className="font-semibold">
            Evolução em {ano}
          </h2>
          <p className="mt-1 text-[13px] text-(--apagado)">
            Saldo acumulado: <span className="font-semibold text-(--texto)">{reais(saldoDoAno)}</span>
          </p>
        </div>
        <div className="flex items-center gap-4 text-[13px]">
          {SERIES.map(({ chave, nome, cor }) => (
            <span key={chave} className="flex items-center gap-2">
              <span className="size-2.5 rounded-full" style={{ background: cor }} />
              {nome}
            </span>
          ))}
          <button
            type="button"
            onClick={() => setEmTabela(!emTabela)}
            className="rounded-full border border-(--linha) px-3 py-1 text-xs hover:bg-(--suave)"
          >
            {emTabela ? "Ver gráfico" : "Ver tabela"}
          </button>
        </div>
      </div>

      {maior === 0 ? (
        <p className="grid min-h-64 flex-1 place-items-center text-[13px] text-(--apagado)">Nenhum lançamento em {ano}.</p>
      ) : emTabela ? (
        <Valores meses={meses} />
      ) : (
        <Colunas meses={meses} topo={topoDoEixo(maior)} />
      )}
    </section>
  );
}

function Colunas({ meses, topo }: { meses: EvolucaoMensal[]; topo: number }) {
  const [ativo, setAtivo] = useState<number | null>(null);
  const mes = ativo === null ? null : meses[ativo];

  return (
    <div className="aparecer mt-6 flex min-h-64 flex-1 gap-3">
      <div aria-hidden="true" className="flex flex-col justify-between pb-6 text-right text-[11px] text-(--apagado)">
        {[1, 0.75, 0.5, 0.25, 0].map((parte) => (
          <span key={parte} className="h-0 -translate-y-2 leading-4">
            {compacto.format(topo * parte)}
          </span>
        ))}
      </div>
      <div className="relative flex flex-1 flex-col">
        <div className="relative flex flex-1 items-stretch" onPointerLeave={() => setAtivo(null)}>
          <div aria-hidden="true" className="absolute inset-0 flex flex-col justify-between">
            {[0, 1, 2, 3, 4].map((i) => (
              <span key={i} className="border-t border-(--linha)" />
            ))}
          </div>
          {meses.map((m, i) => (
            <button
              key={m.mes}
              type="button"
              aria-label={`${MESES_POR_EXTENSO[m.mes - 1]}: renda ${reais(m.receitas)}, gastos ${reais(m.despesas)}`}
              onPointerEnter={() => setAtivo(i)}
              onFocus={() => setAtivo(i)}
              onBlur={() => setAtivo(null)}
              className={`relative flex flex-1 items-end justify-center gap-0.5 rounded-t-lg px-0.5 ${ativo === i ? "bg-(--suave)/70" : ""}`}
            >
              {SERIES.map(({ chave, cor }) => (
                <span
                  key={chave}
                  className="subir w-full max-w-3.5 rounded-t-[4px]"
                  style={{ height: `${(m[chave] / topo) * 100}%`, background: cor, animationDelay: `${200 + i * 35}ms` }}
                />
              ))}
            </button>
          ))}
        </div>
        <div aria-hidden="true" className="flex h-6 items-end text-[11px] text-(--apagado)">
          {meses.map((m) => (
            <span key={m.mes} className="flex-1 text-center">
              {MESES[m.mes - 1]}
            </span>
          ))}
        </div>

        {mes && ativo !== null && (
          <div
            className="pointer-events-none absolute top-0 z-10 rounded-xl border border-(--linha) bg-(--cartao) px-3 py-2 text-xs whitespace-nowrap shadow-lg"
            style={ativo > 5 ? { right: `${((12 - ativo) / 12) * 100}%` } : { left: `${((ativo + 1) / 12) * 100}%` }}
          >
            <p className="font-semibold">{MESES_POR_EXTENSO[mes.mes - 1]}</p>
            <p className="mt-1 text-(--apagado)">Renda: {reais(mes.receitas)}</p>
            <p className="text-(--apagado)">Gastos: {reais(mes.despesas)}</p>
            <p className="mt-1 font-semibold">Saldo: {reais(mes.saldo)}</p>
          </div>
        )}
      </div>
    </div>
  );
}

function Valores({ meses }: { meses: EvolucaoMensal[] }) {
  return (
    <div className="aparecer mt-4 overflow-x-auto">
      <table className="w-full text-right text-[13px] tabular-nums">
        <thead className="text-(--apagado)">
          <tr>
            <th className="py-1 text-left font-medium">Mês</th>
            <th className="font-medium">Renda</th>
            <th className="font-medium">Gastos</th>
            <th className="font-medium">Saldo</th>
          </tr>
        </thead>
        <tbody>
          {meses.map((m) => (
            <tr key={m.mes} className="border-t border-(--linha)">
              <td className="py-1.5 text-left">{MESES_POR_EXTENSO[m.mes - 1]}</td>
              <td>{reais(m.receitas)}</td>
              <td>{reais(m.despesas)}</td>
              <td>{reais(m.saldo)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
