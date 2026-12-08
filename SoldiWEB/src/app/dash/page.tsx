"use client";

import { useState } from "react";
import { Categorias, Indicadores } from "./cartoes";
import { Grafico } from "./grafico";
import { Icone } from "./icones";
import { Lancamentos } from "./lancamentos";
import "./tema.css";

const TEMAS = [
  { id: "claro", nome: "Tema claro", icone: "sol" },
  { id: "escuro", nome: "Tema escuro", icone: "lua" },
] as const;

export default function DashPage() {
  const [tema, setTema] = useState<(typeof TEMAS)[number]["id"]>("claro");
  const [lateralAberta, setLateralAberta] = useState(true);

  const nomeNaBarra = `whitespace-nowrap transition-opacity duration-200 ${lateralAberta ? "opacity-100" : "opacity-0"}`;

  return (
    <div data-tema={tema} className="painel flex min-h-dvh flex-1 bg-(--pagina) font-sans text-(--texto)">
      <aside
        className={`sticky top-0 hidden h-dvh shrink-0 flex-col overflow-hidden border-r border-(--linha) bg-(--lateral) p-3 transition-[width] duration-300 ease-out md:flex ${
          lateralAberta ? "w-58" : "w-[4.5625rem]"
        }`}
      >
        {/* Os ícones ficam parados; só a largura muda e os nomes somem. */}
        <p className="flex items-center gap-2 py-3 pl-2.5 text-lg font-semibold">
          <span className="grid size-7 shrink-0 place-items-center rounded-lg bg-(--destaque) text-sm text-white">S</span>
          <span className={nomeNaBarra}>Soldi</span>
        </p>
        <nav aria-label="Principal" className="mt-3">
          <a
            href="/dash"
            aria-current="page"
            title={lateralAberta ? undefined : "Dashboard"}
            className="flex h-12 items-center gap-3 rounded-xl bg-(--destaque-fundo) pl-[0.97rem] text-sm font-medium text-(--destaque-texto)"
          >
            <span className="shrink-0">
              <Icone nome="dashboard" />
            </span>
            <span className={nomeNaBarra}>Dashboard</span>
          </a>
        </nav>
        <div className="relative mt-auto h-[4.25rem] w-12">
          <span
            aria-hidden="true"
            className={`absolute inset-y-0 left-1.5 w-9 rounded-full bg-(--suave) transition-opacity duration-300 ${
              lateralAberta ? "opacity-0" : "opacity-100"
            }`}
          />
          {TEMAS.map(({ id, nome, icone }, i) => (
            <button
              key={id}
              type="button"
              aria-label={nome}
              aria-pressed={tema === id}
              onClick={() => setTema(id)}
              style={{ transform: lateralAberta ? `translate(${4 + i * 36}px, 36px)` : `translate(8px, ${2 + i * 32}px)` }}
              className={`absolute top-0 left-0 grid size-8 place-items-center rounded-full transition-[transform,background-color,color] duration-300 ease-out ${
                tema === id ? "bg-(--destaque-fundo) text-(--destaque-texto)" : "text-(--apagado)"
              }`}
            >
              <Icone nome={icone} />
            </button>
          ))}
        </div>
      </aside>

      <div className="min-w-0 flex-1">
        <div className="flex items-center gap-4 px-5 py-4 text-[13px]">
          <button
            type="button"
            aria-label="Recolher ou expandir a barra lateral"
            aria-expanded={lateralAberta}
            onClick={() => setLateralAberta(!lateralAberta)}
            className="hidden text-(--apagado) md:block"
          >
            <Icone nome="painel" />
          </button>
          <p className="text-(--apagado)">
            Soldi / <span className="font-semibold text-(--texto)">Visão geral</span>
          </p>
        </div>

        <main className="mx-auto max-w-[1450px] px-5 pt-3 pb-10">
          <header className="surgir flex flex-wrap items-end justify-between gap-3">
            <div>
              <h1 className="text-3xl font-semibold tracking-tight">Visão geral</h1>
              <p className="mt-2 text-[15px] text-(--apagado)">Olá, Arthur. Sua renda e seus gastos deste mês.</p>
            </div>
            <p className="flex items-center gap-2 rounded-full border border-(--linha) px-4 py-2 text-sm">
              <Icone nome="calendario" />
              Dezembro 2026
            </p>
          </header>

          <div className="mt-6 grid gap-4 xl:grid-cols-[minmax(0,1fr)_320px] xl:items-start">
            <div className="flex min-w-0 flex-col gap-4">
              <Indicadores />
              <Grafico />
              <Lancamentos />
            </div>
            <Categorias />
          </div>
        </main>
      </div>
    </div>
  );
}
