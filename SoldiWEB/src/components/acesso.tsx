import type { ReactNode } from "react";
import "@/app/dash/tema.css";

export { Campo, Enviar, mensagemDeErro } from "./campo";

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
