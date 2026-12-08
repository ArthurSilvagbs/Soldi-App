"use client";

import { useState } from "react";
import { CARTAO } from "./cartoes";
import { diaMes, reais } from "./formatar";
import type { Categoria, Gasto, Renda } from "./tipos";

const ABAS = ["Gastos", "Rendas"] as const;

export function Lancamentos({ categorias, gastos, rendas }: { categorias: Categoria[]; gastos: Gasto[]; rendas: Renda[] }) {
  const [aba, setAba] = useState<(typeof ABAS)[number]>("Gastos");

  const nomeCategoria = (id: string) => categorias.find((c) => c.idCategoria === id)?.nome ?? "Sem categoria";

  const linhas =
    aba === "Gastos"
      ? gastos.map((g) => ({ id: g.idGasto, data: g.data, descricao: g.descricao, grupo: nomeCategoria(g.idCategoria), valor: g.valor }))
      : rendas.map((r) => ({ id: r.idRenda, data: r.mesReferencia, descricao: r.nome, grupo: r.descricao, valor: r.valorLiquido }));

  return (
    <section className={`${CARTAO} surgir p-5`} style={{ animationDelay: "160ms" }} aria-label="Lançamentos do mês">
      <div className="relative flex border-b border-(--linha)">
        {/* Sublinhado que desliza até a aba escolhida. */}
        <span
          aria-hidden="true"
          className="absolute -bottom-px left-0 h-0.5 w-24 bg-(--destaque) transition-transform duration-300 ease-out"
          style={{ transform: `translateX(${ABAS.indexOf(aba) * 100}%)` }}
        />
        {ABAS.map((nome) => (
          <button
            key={nome}
            type="button"
            aria-pressed={aba === nome}
            onClick={() => setAba(nome)}
            className={`w-24 pb-3 text-sm ${aba === nome ? "font-semibold" : "text-(--apagado)"}`}
          >
            {nome}
          </button>
        ))}
      </div>
      <div className="overflow-x-auto">
        <table className="w-full text-left text-[13px] whitespace-nowrap">
          <thead className="text-(--apagado)">
            <tr>
              <th className="px-2 py-3 font-medium">Data</th>
              <th className="px-2 font-medium">Descrição</th>
              <th className="px-2 font-medium">{aba === "Gastos" ? "Categoria" : "Detalhe"}</th>
              <th className="px-2 text-right font-medium">Valor</th>
            </tr>
          </thead>
          <tbody key={aba}>
            {linhas.map(({ id, data, descricao, grupo, valor }, i) => (
              <tr
                key={id}
                className="surgir border-t border-(--linha) hover:bg-(--suave)"
                style={{ animationDelay: `${i * 45}ms` }}
              >
                <td className="px-2 py-3 text-(--apagado)">{diaMes(data)}</td>
                <td className="px-2 font-semibold">{descricao}</td>
                <td className="px-2">
                  <span className="rounded-md bg-(--suave) px-2 py-1 text-xs text-(--apagado)">{grupo}</span>
                </td>
                <td className="px-2 text-right tabular-nums">{reais(valor)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
