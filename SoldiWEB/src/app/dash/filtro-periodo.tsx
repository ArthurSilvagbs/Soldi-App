import type { SelectHTMLAttributes } from "react";
import { CARTAO } from "./cartoes";
import { MESES_POR_EXTENSO } from "./formatar";
import { Icone } from "./icones";

const ANOS = 6;

type Props = {
  mes: number;
  ano: number;
  anoAtual: number;
  aoMudarMes: (mes: number) => void;
  aoMudarAno: (ano: number) => void;
};

/** Mês e ano num controle só, separados por um risco. */
export function FiltroPeriodo({ mes, ano, anoAtual, aoMudarMes, aoMudarAno }: Props) {
  return (
    <div className={`${CARTAO} flex items-center gap-1 border border-(--linha) p-1`}>
      <span className="ml-1 grid size-8 place-items-center rounded-xl bg-(--destaque-fundo) text-(--destaque-texto)">
        <Icone nome="calendario" />
      </span>
      <Opcoes aria-label="Mês" value={mes} onChange={(e) => aoMudarMes(Number(e.target.value))}>
        {MESES_POR_EXTENSO.map((nome, i) => (
          <option key={nome} value={i + 1}>
            {nome}
          </option>
        ))}
      </Opcoes>
      <span aria-hidden="true" className="h-5 w-px bg-(--linha)" />
      <Opcoes aria-label="Ano" value={ano} onChange={(e) => aoMudarAno(Number(e.target.value))}>
        {Array.from({ length: ANOS }, (_, i) => anoAtual - i).map((opcao) => (
          <option key={opcao}>{opcao}</option>
        ))}
      </Opcoes>
    </div>
  );
}

/** Lista sem a aparência do navegador, com a nossa seta. */
function Opcoes(lista: SelectHTMLAttributes<HTMLSelectElement>) {
  return (
    <span className="relative">
      <select
        {...lista}
        className="cursor-pointer appearance-none rounded-xl bg-transparent py-2 pr-8 pl-3 text-sm font-semibold outline-none hover:bg-(--suave) focus-visible:ring-2 focus-visible:ring-(--destaque) *:bg-(--cartao) *:font-normal *:text-(--texto)"
      />
      <span aria-hidden="true" className="pointer-events-none absolute top-1/2 right-2 -translate-y-1/2 text-(--apagado)">
        <Icone nome="seta" />
      </span>
    </span>
  );
}
