import type { ReactNode } from "react";
import { Icone } from "@/app/dash/icones";

/** Caixa suspensa central, com fundo escurecido, pra cadastro ou detalhe de algo. */
export function Modal({ titulo, aoFechar, children }: { titulo: string; aoFechar: () => void; children: ReactNode }) {
  return (
    <div
      role="presentation"
      onClick={aoFechar}
      className="fixed inset-0 z-20 flex items-center justify-center bg-black/40 p-4"
    >
      <div
        role="dialog"
        aria-labelledby="titulo-modal"
        onClick={(evento) => evento.stopPropagation()}
        className="aparecer w-full max-w-md rounded-2xl bg-(--cartao) p-7 shadow-xl"
      >
        <div className="flex items-center justify-between">
          <h2 id="titulo-modal" className="text-xl font-semibold tracking-tight">
            {titulo}
          </h2>
          <button type="button" aria-label="Fechar" onClick={aoFechar} className="text-(--apagado) hover:text-(--texto)">
            <Icone nome="fechar" />
          </button>
        </div>
        <div className="mt-5">{children}</div>
      </div>
    </div>
  );
}
