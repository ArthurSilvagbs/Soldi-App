"use client";

import { useEffect, useRef, useState, type PointerEvent } from "react";
import { CARTAO } from "./cartoes";
import { MESES, reais } from "./formatar";
import type { EvolucaoMensal } from "./tipos";

const ALTURA = 230;
const MARGEM = { cima: 10, baixo: 26, esquerda: 52, direita: 12 };
const SERIES = [
  { chave: "receitas", nome: "Renda", cor: "var(--renda)" },
  { chave: "despesas", nome: "Gastos", cor: "var(--gasto)" },
] as const;

export function Grafico({ evolucaoMensal }: { evolucaoMensal: EvolucaoMensal[] }) {
  const [periodo, setPeriodo] = useState(6);
  const [emTabela, setEmTabela] = useState(false);
  const meses = evolucaoMensal.slice(-periodo);

  if (meses.length === 0) return null;

  const botao = "rounded-full border border-(--linha) px-3 py-1 text-xs hover:bg-(--suave)";

  return (
    <section className={`${CARTAO} surgir p-5`} style={{ animationDelay: "80ms" }} aria-labelledby="titulo-evolucao">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 id="titulo-evolucao" className="font-semibold">
          Evolução
        </h2>
        <div className="flex gap-2">
          <button type="button" className={botao} onClick={() => setEmTabela(!emTabela)}>
            {emTabela ? "Ver gráfico" : "Ver tabela"}
          </button>
          <button type="button" className={botao} onClick={() => setPeriodo(periodo === 6 ? 12 : 6)}>
            {periodo === 6 ? "Ver 12 meses" : "Ver 6 meses"}
          </button>
        </div>
      </div>

      <div className="mt-3 flex gap-5 text-[13px]">
        {SERIES.map(({ chave, nome, cor }) => (
          <span key={chave} className="flex items-center gap-2">
            <span className="size-2.5 rounded-full" style={{ background: cor }} />
            {nome}
          </span>
        ))}
      </div>

      {/* A key muda junto com a visão, então o conteúdo entra de novo, animado. */}
      <div key={`${periodo}-${emTabela}`} className="aparecer">
        {emTabela ? <Valores meses={meses} /> : <Linhas meses={meses} />}
      </div>
    </section>
  );
}

function Linhas({ meses }: { meses: EvolucaoMensal[] }) {
  const caixa = useRef<HTMLDivElement>(null);
  const [largura, setLargura] = useState(0);
  const [ativo, setAtivo] = useState<number | null>(null);

  useEffect(() => {
    const observador = new ResizeObserver(([entrada]) => setLargura(entrada.contentRect.width));
    observador.observe(caixa.current!);
    return () => observador.disconnect();
  }, []);

  const maior = Math.max(...meses.flatMap((m) => [m.receitas, m.despesas]));
  const teto = Math.ceil(maior / 2000) * 2000;
  const util = Math.max(largura - MARGEM.esquerda - MARGEM.direita, 0);
  const x = (i: number) => MARGEM.esquerda + (util * i) / (meses.length - 1);
  const y = (valor: number) => MARGEM.cima + (ALTURA - MARGEM.cima - MARGEM.baixo) * (1 - valor / teto);

  const apontar = (evento: PointerEvent<SVGSVGElement>) => {
    const posicao = evento.clientX - evento.currentTarget.getBoundingClientRect().left;
    const indice = Math.round(((posicao - MARGEM.esquerda) / util) * (meses.length - 1));
    setAtivo(Math.min(Math.max(indice, 0), meses.length - 1));
  };

  // O índice pode sobrar de quando o período era maior.
  const indice = ativo !== null && ativo < meses.length ? ativo : null;
  const marcado = indice ?? meses.length - 1;

  return (
    <div ref={caixa} className="relative mt-3" style={{ height: ALTURA }}>
      {largura > 0 && (
        <svg
          width={largura}
          height={ALTURA}
          role="img"
          aria-label="Renda e gastos por mês"
          onPointerMove={apontar}
          onPointerLeave={() => setAtivo(null)}
        >
          {[0, 0.25, 0.5, 0.75, 1].map((parte) => (
            <g key={parte}>
              <line x1={MARGEM.esquerda} x2={largura - MARGEM.direita} y1={y(teto * parte)} y2={y(teto * parte)} stroke="var(--linha)" />
              <text x={MARGEM.esquerda - 10} y={y(teto * parte) + 4} textAnchor="end" fontSize="11" fill="var(--apagado)">
                {((teto * parte) / 1000).toLocaleString("pt-BR")}k
              </text>
            </g>
          ))}
          {meses.map((m, i) => (
            <text key={m.mes} x={x(i)} y={ALTURA - 6} textAnchor={i === meses.length - 1 ? "end" : "middle"} fontSize="11" fill="var(--apagado)">
              {MESES[m.mes - 1]}
            </text>
          ))}
          {indice !== null && (
            <line x1={x(indice)} x2={x(indice)} y1={MARGEM.cima} y2={y(0)} stroke="var(--apagado)" strokeDasharray="3 3" />
          )}
          {SERIES.map(({ chave, cor }) => (
            <g key={chave}>
              <polyline
                className="desenhar"
                pathLength={1}
                points={meses.map((m, i) => `${x(i)},${y(m[chave])}`).join(" ")}
                fill="none"
                stroke={cor}
                strokeWidth="2"
                strokeLinejoin="round"
              />
              <circle className="aparecer" style={{ animationDelay: indice === null ? "1s" : "0s" }} cx={x(marcado)} cy={y(meses[marcado][chave])} r="4" fill={cor} stroke="var(--cartao)" strokeWidth="2" />
            </g>
          ))}
        </svg>
      )}

      {indice !== null && (
        <div
          className="pointer-events-none absolute top-2 rounded-lg border border-(--linha) bg-(--cartao) px-3 py-2 text-xs whitespace-nowrap shadow-lg"
          style={x(indice) > largura / 2 ? { right: largura - x(indice) + 10 } : { left: x(indice) + 10 }}
        >
          <p className="font-semibold">{MESES[meses[indice].mes - 1]}</p>
          <p className="text-(--apagado)">Renda: {reais(meses[indice].receitas)}</p>
          <p className="text-(--apagado)">Gastos: {reais(meses[indice].despesas)}</p>
          <p>Saldo: {reais(meses[indice].saldo)}</p>
        </div>
      )}
    </div>
  );
}

function Valores({ meses }: { meses: EvolucaoMensal[] }) {
  return (
    <div className="mt-3 overflow-auto" style={{ height: ALTURA }}>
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
              <td className="py-1.5 text-left">{MESES[m.mes - 1]}</td>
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
