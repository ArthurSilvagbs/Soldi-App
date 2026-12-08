"use client";

import { useState } from "react";
import { Categorias, Indicadores } from "./cartoes";
import { Grafico } from "./grafico";
import { Icone } from "./icones";
import { Lancamentos } from "./lancamentos";
import type { Categoria, DespesaPorCategoria, EvolucaoMensal, Gasto, Renda } from "./tipos";

export default function DashPage() {
  // TODO: buscar da API (ver lib/api.ts) e preencher esses estados.
  const [categorias] = useState<Categoria[]>([]);
  const [gastos] = useState<Gasto[]>([]);
  const [rendas] = useState<Renda[]>([]);
  const [evolucaoMensal] = useState<EvolucaoMensal[]>([]);
  const [despesasPorCategoria] = useState<DespesaPorCategoria[]>([]);

  return (
    <>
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
          <Indicadores evolucaoMensal={evolucaoMensal} />
          <Grafico evolucaoMensal={evolucaoMensal} />
          <Lancamentos categorias={categorias} gastos={gastos} rendas={rendas} />
        </div>
        <Categorias despesasPorCategoria={despesasPorCategoria} />
      </div>
    </>
  );
}
