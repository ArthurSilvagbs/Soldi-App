import type { ReactNode } from "react";
import { Numero } from "./animacao";
import { reais } from "./formatar";

export const CARTAO = "rounded-2xl bg-(--cartao) shadow-[0_6px_20px_-12px_rgb(15_23_42/0.25)]";

/** Cartão principal: o que sobrou no mês e quanto da renda já foi embora. */
export function Sobra({ renda, gastos, periodo }: { renda: number; gastos: number; periodo: string }) {
  const saldo = renda - gastos;
  const usado = renda > 0 ? (gastos / renda) * 100 : 0;
  const situacao =
    renda === 0
      ? "Cadastre a renda do mês para acompanhar o quanto foi comprometido."
      : saldo < 0
        ? `⚠ Os gastos passaram a renda em ${reais(-saldo)}.`
        : `${usado.toFixed(0)}% da renda comprometida.`;

  return (
    <section
      aria-label="Saldo do mês"
      className="surgir relative overflow-hidden rounded-3xl bg-[linear-gradient(135deg,#0a1f52_0%,#143c9c_55%,#2563eb_100%)] p-7 text-white shadow-[0_24px_40px_-24px_rgb(20_60_156/0.8)]"
    >
      {/* Dois círculos de luz, só decoração. */}
      <span aria-hidden="true" className="absolute -top-24 -right-16 size-64 rounded-full bg-white/10 blur-2xl" />
      <span aria-hidden="true" className="absolute -right-10 -bottom-28 size-56 rounded-full border border-white/15" />
      <div className="relative">
        <p className="text-sm text-blue-100">Sobra em {periodo}</p>
        <p className="mt-2 text-4xl font-semibold tracking-tight sm:text-5xl">
          <Numero valor={saldo} formatar={reais} />
        </p>
        <div
          role="meter"
          aria-label="Renda comprometida"
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={Math.round(Math.min(usado, 100))}
          className="mt-7 h-2 overflow-hidden rounded-full bg-white/20"
        >
          <div className="crescer h-full rounded-full bg-white" style={{ width: `${Math.min(usado, 100)}%` }} />
        </div>
        <p className="mt-3 text-[13px] text-blue-100">{situacao}</p>
      </div>
    </section>
  );
}

type PropsTotal = {
  rotulo: string;
  valor: number;
  periodo: string;
  cor: string;
  /** Um valor por mês, de janeiro até o mês atual. */
  historico: number[];
  subirEhBom: boolean;
  atraso: string;
  children: ReactNode;
};

export function Total({ rotulo, valor, periodo, cor, historico, subirEhBom, atraso, children }: PropsTotal) {
  const anterior = historico.at(-2) ?? 0;
  const diferenca = anterior > 0 ? ((valor - anterior) / anterior) * 100 : null;
  const bom = diferenca !== null && diferenca >= 0 === subirEhBom;

  return (
    <section className={`${CARTAO} surgir flex flex-col rounded-3xl p-6`} style={{ animationDelay: atraso }} aria-label={rotulo}>
      <div className="flex items-center justify-between gap-3">
        <h2 className="text-sm text-(--apagado)">{rotulo}</h2>
        <span
          className="grid size-9 place-items-center rounded-xl"
          style={{ color: cor, background: `color-mix(in srgb, ${cor} 14%, transparent)` }}
        >
          {children}
        </span>
      </div>
      <p className="mt-3 text-3xl font-semibold tracking-tight">
        <Numero valor={valor} formatar={reais} />
      </p>
      <p className="mt-1 text-xs text-(--apagado)">
        {diferenca === null ? (
          periodo
        ) : (
          <>
            <span className={`font-semibold ${bom ? "text-(--bom)" : "text-(--ruim)"}`}>
              {diferenca >= 0 ? "↑" : "↓"} {Math.abs(diferenca).toFixed(0)}%
            </span>{" "}
            sobre o mês anterior
          </>
        )}
      </p>
      <Linha valores={historico} cor={cor} />
    </section>
  );
}

/** Tendência em miniatura, sem eixos: os números exatos estão no gráfico do ano. */
function Linha({ valores, cor }: { valores: number[]; cor: string }) {
  const maior = Math.max(...valores, 0);
  if (valores.length < 2 || maior === 0) return <div className="mt-auto h-12" />;

  const pontos = valores.map((v, i) => `${(i / (valores.length - 1)) * 100},${36 - (v / maior) * 32}`).join(" ");

  return (
    <svg aria-hidden="true" viewBox="0 0 100 40" preserveAspectRatio="none" className="aparecer mt-auto h-12 w-full pt-2">
      <polygon points={`0,40 ${pontos} 100,40`} fill={cor} opacity="0.12" />
      <polyline points={pontos} fill="none" stroke={cor} strokeWidth="2" vectorEffect="non-scaling-stroke" strokeLinejoin="round" />
    </svg>
  );
}
