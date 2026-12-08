import type { InputHTMLAttributes, ReactNode } from "react";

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

/** Mesmo rótulo do Campo, mas só para mostrar um valor (visualização em detalhe). */
export function Detalhe({ rotulo, valor }: { rotulo: string; valor: string }) {
  return (
    <label className="block text-[13px] font-medium">
      {rotulo}
      <input value={valor} readOnly disabled className={`${ESTILO_INPUT} cursor-default`} />
    </label>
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
