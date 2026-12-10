"use client";

import { useCallback, useState } from "react";
import {
  relatorioDespesasAnualPorCategoria,
  relatorioDespesasMesAtual,
  relatorioDespesasPorCategoria,
  relatorioEvolucaoAnual,
  relatorioReceitasMesAtual,
} from "@/lib/api";
import { ErroComRetentativa } from "@/components/erro-com-retentativa";
import { Sobra, Total } from "./cartoes";
import { FiltroPeriodo } from "./filtro-periodo";
import { MESES_POR_EXTENSO } from "./formatar";
import { Evolucao } from "./grafico";
import { Icone } from "./icones";
import { coresDasCategorias, RankingDoAno, RoscaDoMes } from "./por-categoria";
import type { DespesaPorCategoria, EvolucaoMensal } from "./tipos";
import { useDados } from "./use-dados";

export default function DashPage() {
  const [hoje] = useState(() => new Date());
  const mesAtual = hoje.getMonth() + 1;
  const anoAtual = hoje.getFullYear();
  const [mes, setMes] = useState(mesAtual);
  const [ano, setAno] = useState(anoAtual);

  // Um espaço da tela para cada endpoint de /relatorio.
  const despesas = useDados<{ valor: number }>(relatorioDespesasMesAtual);
  const receitas = useDados<{ valor: number }>(relatorioReceitasMesAtual);
  const doMes = useDados<DespesaPorCategoria[]>(useCallback(() => relatorioDespesasPorCategoria(mes, ano), [mes, ano]));
  const doAno = useDados<DespesaPorCategoria[]>(useCallback(() => relatorioDespesasAnualPorCategoria(ano), [ano]));
  const evolucao = useDados<EvolucaoMensal[]>(useCallback(() => relatorioEvolucaoAnual(ano), [ano]));
  // As miniaturas dos cartões são sempre do ano atual, qualquer que seja o filtro.
  const evolucaoAtual = useDados<EvolucaoMensal[]>(useCallback(() => relatorioEvolucaoAnual(anoAtual), [anoAtual]));

  const buscas = [despesas, receitas, doMes, doAno, evolucao, evolucaoAtual];
  const erro = buscas.find((busca) => busca.erro)?.erro;
  const carregando = buscas.some((busca) => !busca.dados);
  const historico = evolucaoAtual.dados?.slice(0, mesAtual) ?? [];
  const periodoAtual = `${MESES_POR_EXTENSO[mesAtual - 1].toLowerCase()} de ${anoAtual}`;
  const cores = coresDasCategorias(doAno.dados ?? []);

  return (
    <>
      <header className="surgir flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-3xl font-semibold tracking-tight">Visão geral</h1>
          <p className="mt-2 text-[15px] text-(--apagado)">Sua renda e seus gastos em um só lugar.</p>
        </div>
        <FiltroPeriodo mes={mes} ano={ano} anoAtual={anoAtual} aoMudarMes={setMes} aoMudarAno={setAno} />
      </header>

      {/* Sem todos os dados, não mostra nada: um "R$ 0,00" provisório pareceria um número real. */}
      {erro ? (
        <ErroComRetentativa
          className="mt-6"
          mensagem={erro}
          aoTentar={() => buscas.forEach((busca) => busca.erro && busca.recarregar())}
        />
      ) : carregando ? (
        <p className="mt-6 text-[13px] text-(--apagado)">Carregando...</p>
      ) : (
        <div className="mt-6 grid gap-5 sm:grid-cols-2 xl:grid-cols-12 [&>section]:xl:col-span-3">
          <div className="grid sm:col-span-2 xl:col-span-6">
            <Sobra renda={receitas.dados?.valor ?? 0} gastos={despesas.dados?.valor ?? 0} periodo={periodoAtual} />
          </div>
          <Total
            rotulo="Renda do mês"
            valor={receitas.dados?.valor ?? 0}
            periodo={periodoAtual}
            cor="var(--renda)"
            historico={historico.map((m) => m.receitas)}
            subirEhBom
            atraso="60ms"
          >
            <Icone nome="carteira" />
          </Total>
          <Total
            rotulo="Gastos do mês"
            valor={despesas.dados?.valor ?? 0}
            periodo={periodoAtual}
            cor="var(--gasto)"
            historico={historico.map((m) => m.despesas)}
            subirEhBom={false}
            atraso="120ms"
          >
            <Icone nome="recibo" />
          </Total>

          <div className="grid min-w-0 sm:col-span-2 xl:col-span-8">
            <Evolucao meses={evolucao.dados ?? []} ano={ano} />
          </div>
          <div className="grid sm:col-span-2 xl:col-span-4">
            <RoscaDoMes itens={doMes.dados ?? []} cores={cores} periodo={`${MESES_POR_EXTENSO[mes - 1]} de ${ano}`} />
          </div>
          <div className="sm:col-span-2 xl:col-span-12">
            <RankingDoAno itens={doAno.dados ?? []} cores={cores} periodo={String(ano)} />
          </div>
        </div>
      )}
    </>
  );
}
