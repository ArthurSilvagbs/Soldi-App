import type { InputHTMLAttributes, ReactNode } from "react";
import "@/app/dash/tema.css";

/** Moldura das telas de entrada (login e cadastro), com a identidade do dash. */
export function TelaAcesso({
  titulo,
  subtitulo,
  rodape,
  children,
}: {
  titulo: string;
  subtitulo: string;
  rodape: ReactNode;
  children: ReactNode;
}) {
  return (
    <main className="painel flex min-h-dvh flex-1 flex-col items-center justify-center bg-(--pagina) px-4 py-10 font-sans text-(--texto)">
      <p className="surgir flex items-center gap-2 text-lg font-semibold">
        <span className="grid size-8 place-items-center rounded-lg bg-(--destaque) text-sm text-white">S</span>
        Soldi
      </p>
      <section
        className="surgir mt-6 w-full max-w-sm rounded-2xl bg-(--cartao) p-7 shadow-[0_6px_20px_-12px_rgb(15_23_42/0.25)]"
        style={{ animationDelay: "80ms" }}
      >
        <h1 className="text-2xl font-semibold tracking-tight">{titulo}</h1>
        <p className="mt-1 text-sm text-(--apagado)">{subtitulo}</p>
        {children}
      </section>
      <p className="surgir mt-5 text-sm text-(--apagado)" style={{ animationDelay: "160ms" }}>
        {rodape}
      </p>
    </main>
  );
}

export function Campo({ rotulo, ...input }: { rotulo: string } & InputHTMLAttributes<HTMLInputElement>) {
  return (
    <label className="block text-[13px] font-medium">
      {rotulo}
      <input
        {...input}
        required
        className="mt-1.5 block w-full rounded-xl border border-(--linha) bg-(--suave) px-3.5 py-2.5 text-sm font-normal outline-none placeholder:text-(--apagado) focus:border-(--destaque) focus:ring-3 focus:ring-(--destaque-fundo)"
      />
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
