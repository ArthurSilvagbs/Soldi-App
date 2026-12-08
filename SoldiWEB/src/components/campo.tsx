import type { InputHTMLAttributes, ReactNode, SelectHTMLAttributes } from "react";
import { MESES_POR_EXTENSO } from "@/app/dash/formatar";
import { Icone } from "@/app/dash/icones";

const ESTILO_INPUT =
  "mt-1.5 block w-full rounded-xl border border-(--linha) bg-(--suave) px-3.5 py-2.5 text-sm font-normal outline-none placeholder:text-(--apagado) focus:border-(--destaque) focus:ring-3 focus:ring-(--destaque-fundo)";

/** Campo de formulário: todo cadastro usa isso, um rótulo por cima do input. */
export function Campo({ rotulo, ...input }: { rotulo: string } & InputHTMLAttributes<HTMLInputElement>) {
  return (
    <label className="block text-[13px] font-medium">
      {rotulo}
      <input {...input} required className={ESTILO_INPUT} />
    </label>
  );
}

const doisDecimais = new Intl.NumberFormat("pt-BR", { minimumFractionDigits: 2 });
const MAX_DIGITOS = 13;

type PropsReais = { rotulo: string; /** Em centavos; 0 deixa o campo vazio. */ centavos: number; aoMudar: (centavos: number) => void };

/** Valor em reais: os dígitos entram pela direita, como em caixa eletrônico (1, 2, 3 vira 1,23). */
export function CampoReais({ rotulo, centavos, aoMudar }: PropsReais) {
  return (
    <Campo
      rotulo={rotulo}
      inputMode="numeric"
      placeholder="0,00"
      value={centavos ? doisDecimais.format(centavos / 100) : ""}
      onChange={(e) => aoMudar(Number(e.target.value.replace(/\D/g, "").slice(0, MAX_DIGITOS)))}
    />
  );
}

const ANOS_PARA_TRAS = 5;

type PropsMesAno = {
  rotulo: string;
  /** "01" a "12", ou "" enquanto nada foi escolhido. */
  mes: string;
  ano: string;
  aoMudarMes: (mes: string) => void;
  aoMudarAno: (ano: string) => void;
};

/** Mês e ano em duas listas lado a lado: o mês ocupa o espaço que sobra. */
export function CampoMesAno({ rotulo, mes, ano, aoMudarMes, aoMudarAno }: PropsMesAno) {
  const anoAtual = new Date().getFullYear();
  // Do ano que vem até alguns anos atrás; um registro mais antigo mantém o ano dele na lista.
  const anos = Array.from({ length: ANOS_PARA_TRAS + 2 }, (_, i) => String(anoAtual + 1 - i));
  if (ano && !anos.includes(ano)) anos.push(ano);

  return (
    <fieldset className="text-[13px] font-medium">
      <legend>{rotulo}</legend>
      <div className="flex gap-3">
        <div className="min-w-0 flex-1">
          <Lista aria-label="Mês" vazio="Mês" value={mes} onChange={(e) => aoMudarMes(e.target.value)}>
            {MESES_POR_EXTENSO.map((nome, i) => (
              <option key={nome} value={String(i + 1).padStart(2, "0")}>
                {nome}
              </option>
            ))}
          </Lista>
        </div>
        <div className="w-28">
          <Lista aria-label="Ano" vazio="Ano" value={ano} onChange={(e) => aoMudarAno(e.target.value)}>
            {anos.map((opcao) => (
              <option key={opcao}>{opcao}</option>
            ))}
          </Lista>
        </div>
      </div>
    </fieldset>
  );
}

/** Lista de opções com rótulo por cima, começando vazia. */
export function CampoLista({ rotulo, ...lista }: { rotulo: string; vazio: string } & SelectHTMLAttributes<HTMLSelectElement>) {
  return (
    <label className="block text-[13px] font-medium">
      {rotulo}
      <Lista {...lista} />
    </label>
  );
}

function Lista({ vazio, children, ...select }: { vazio: string } & SelectHTMLAttributes<HTMLSelectElement>) {
  return (
    <span className="relative block">
      <select
        {...select}
        required
        className={`${ESTILO_INPUT} cursor-pointer appearance-none pr-9 invalid:text-(--apagado) *:bg-(--cartao) *:text-(--texto)`}
      >
        <option value="" disabled>
          {vazio}
        </option>
        {children}
      </select>
      <span aria-hidden="true" className="pointer-events-none absolute top-1/2 right-3 mt-[3px] -translate-y-1/2 text-(--apagado)">
        <Icone nome="seta" />
      </span>
    </span>
  );
}

export function Enviar({ enviando, erro, children }: { enviando: boolean; erro: string; children: ReactNode }) {
  return (
    <>
      {erro && (
        <p role="alert" className="aparecer text-[13px] text-(--ruim)">
          {erro}
        </p>
      )}
      <button
        type="submit"
        disabled={enviando}
        className="w-full rounded-xl bg-(--destaque) py-2.5 text-sm font-semibold text-white hover:brightness-110 focus-visible:ring-3 focus-visible:ring-(--destaque-fundo) disabled:opacity-60"
      >
        {enviando ? "Aguarde..." : children}
      </button>
    </>
  );
}

/** O fetch lança TypeError quando nem chega ao servidor (fora do ar ou CORS). */
export function mensagemDeErro(erro: unknown) {
  if (erro instanceof TypeError) return "Não consegui falar com o servidor.";
  return erro instanceof Error ? erro.message : "Algo deu errado.";
}
