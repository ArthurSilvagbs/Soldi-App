import { useContext, useId, useState, type InputHTMLAttributes, type ReactNode, type SelectHTMLAttributes } from "react";
import { MESES_POR_EXTENSO } from "@/app/dash/formatar";
import { Icone } from "@/app/dash/icones";
import { ContextoDeErros } from "./envio";

const ESTILO_INPUT =
  "mt-1.5 block w-full rounded-lg border bg-(--suave) px-3.5 py-2.5 text-sm font-normal outline-none placeholder:text-(--apagado) focus:border-(--destaque) focus:ring-3 focus:ring-(--destaque-fundo)";
const BORDA_NORMAL = "border-(--linha)";
const BORDA_ERRO = "border-(--ruim)";

function useErroDoCampo(nome?: string) {
  const { erros, limpar } = useContext(ContextoDeErros);

  return {
    erro: nome ? erros[nome] : undefined,
    limparErro: () => {
      if (nome) limpar(nome);
    },
  };
}

function MensagemDoCampo({ id, erro }: { id: string; erro?: string }) {
  if (!erro) return null;

  return (
    <p id={id} className="aparecer mt-1.5 text-[12px] text-(--ruim)">
      {erro}
    </p>
  );
}

/** Campo de formulário: todo cadastro usa isso, um rótulo por cima do input. */
export function Campo({
  rotulo,
  adorno,
  opcional,
  dica,
  prefixo,
  onChange,
  ...input
}: { rotulo: string; adorno?: ReactNode; opcional?: boolean; dica?: string; prefixo?: string } & InputHTMLAttributes<HTMLInputElement>) {
  const id = useId();
  const { erro, limparErro } = useErroDoCampo(input.name);
  const textoAbaixo = dica ?? (opcional ? "Opcional" : undefined);

  return (
    <div>
      <label className="block text-[13px] font-medium">
        {rotulo}
        <span className="relative block">
          {prefixo && (
            <span aria-hidden="true" className="pointer-events-none absolute top-1/2 left-3.5 -translate-y-1/2 text-sm text-(--apagado)">
              {prefixo}
            </span>
          )}
          <input
            {...input}
            required={!opcional}
            aria-invalid={erro ? true : undefined}
            aria-describedby={erro ? id : undefined}
            onChange={(e) => {
              limparErro();
              onChange?.(e);
            }}
            className={`${ESTILO_INPUT} ${erro ? BORDA_ERRO : BORDA_NORMAL} ${adorno ? "pr-12" : ""} ${prefixo ? "pl-10" : ""}`}
          />
          {adorno}
        </span>
      </label>
      <MensagemDoCampo id={id} erro={erro} />
      {!erro && textoAbaixo && <p className="mt-1.5 text-[12px] text-(--apagado)">{textoAbaixo}</p>}
    </div>
  );
}

export function CampoSenha(props: { rotulo: string } & InputHTMLAttributes<HTMLInputElement>) {
  const [visivel, setVisivel] = useState(false);

  return (
    <Campo
      {...props}
      type={visivel ? "text" : "password"}
      adorno={
        <button
          type="button"
          onClick={() => setVisivel((atual) => !atual)}
          aria-label={visivel ? "Ocultar senha" : "Mostrar senha"}
          aria-pressed={visivel}
          className="absolute top-1/2 right-2 mt-[3px] grid size-8 -translate-y-1/2 place-items-center rounded-lg text-(--apagado) hover:text-(--texto) focus-visible:ring-3 focus-visible:ring-(--destaque-fundo)"
        >
          <Icone nome={visivel ? "olhoRiscado" : "olho"} />
        </button>
      }
    />
  );
}

const doisDecimais = new Intl.NumberFormat("pt-BR", { minimumFractionDigits: 2 });
const MAX_DIGITOS = 13;

type PropsReais = {
  rotulo: string;
  nome: string;
  /** Em centavos; 0 deixa o campo vazio. */
  centavos: number;
  aoMudar: (centavos: number) => void;
  opcional?: boolean;
  dica?: string;
};

/** Valor em reais: os dígitos entram pela direita, como em caixa eletrônico (1, 2, 3 vira 1,23). */
export function CampoReais({ rotulo, nome, centavos, aoMudar, opcional, dica }: PropsReais) {
  return (
    <Campo
      rotulo={rotulo}
      name={nome}
      opcional={opcional}
      dica={dica}
      prefixo="R$"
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
  nome: string;
  /** "01" a "12", ou "" enquanto nada foi escolhido. */
  mes: string;
  ano: string;
  aoMudarMes: (mes: string) => void;
  aoMudarAno: (ano: string) => void;
  anosParaFrente?: number;
};

/** Mês e ano em duas listas lado a lado: o mês ocupa o espaço que sobra. */
export function CampoMesAno({ rotulo, nome, mes, ano, aoMudarMes, aoMudarAno, anosParaFrente = 1 }: PropsMesAno) {
  const id = useId();
  const { erro, limparErro } = useErroDoCampo(nome);
  const anoAtual = new Date().getFullYear();
  // De alguns anos à frente até alguns anos atrás; um registro mais antigo mantém o ano dele na lista.
  const anos = Array.from({ length: ANOS_PARA_TRAS + anosParaFrente + 1 }, (_, i) => String(anoAtual + anosParaFrente - i));
  if (ano && !anos.includes(ano)) anos.push(ano);

  return (
    <fieldset className="text-[13px] font-medium" aria-describedby={erro ? id : undefined}>
      <legend>{rotulo}</legend>
      <div className="flex gap-3">
        <div className="min-w-0 flex-1">
          <Lista
            aria-label="Mês"
            name={nome}
            vazio="Mês"
            invalido={Boolean(erro)}
            value={mes}
            onChange={(e) => {
              limparErro();
              aoMudarMes(e.target.value);
            }}
          >
            {MESES_POR_EXTENSO.map((nomeDoMes, i) => (
              <option key={nomeDoMes} value={String(i + 1).padStart(2, "0")}>
                {nomeDoMes}
              </option>
            ))}
          </Lista>
        </div>
        <div className="w-28">
          <Lista
            aria-label="Ano"
            name={nome}
            vazio="Ano"
            invalido={Boolean(erro)}
            value={ano}
            onChange={(e) => {
              limparErro();
              aoMudarAno(e.target.value);
            }}
          >
            {anos.map((opcao) => (
              <option key={opcao}>{opcao}</option>
            ))}
          </Lista>
        </div>
      </div>
      <MensagemDoCampo id={id} erro={erro} />
    </fieldset>
  );
}

/** Lista de opções com rótulo por cima, começando vazia. */
export function CampoLista({ rotulo, onChange, ...lista }: { rotulo: string; vazio: string } & SelectHTMLAttributes<HTMLSelectElement>) {
  const id = useId();
  const { erro, limparErro } = useErroDoCampo(lista.name);

  return (
    <div>
      <label className="block text-[13px] font-medium">
        {rotulo}
        <Lista
          {...lista}
          invalido={Boolean(erro)}
          aria-describedby={erro ? id : undefined}
          onChange={(e) => {
            limparErro();
            onChange?.(e);
          }}
        />
      </label>
      <MensagemDoCampo id={id} erro={erro} />
    </div>
  );
}

function Lista({ vazio, invalido, children, ...select }: { vazio: string; invalido?: boolean } & SelectHTMLAttributes<HTMLSelectElement>) {
  return (
    <span className="relative block">
      <select
        {...select}
        required
        aria-invalid={invalido ? true : undefined}
        className={`${ESTILO_INPUT} ${invalido ? BORDA_ERRO : BORDA_NORMAL} cursor-pointer appearance-none pr-9 invalid:text-(--apagado) *:bg-(--cartao) *:text-(--texto)`}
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

export function MensagemDeErro({ children }: { children: ReactNode }) {
  return (
    <p role="alert" className="aparecer text-[13px] text-(--ruim)">
      {children}
    </p>
  );
}

export function Enviar({ enviando, erro, children }: { enviando: boolean; erro: string; children: ReactNode }) {
  return (
    <>
      {erro && <MensagemDeErro>{erro}</MensagemDeErro>}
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
