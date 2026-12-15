import { useEffect, type ReactNode } from "react";
import { Icone } from "@/app/dash/icones";

type Props = { titulo: string; subtitulo?: string; estreito?: boolean; aoFechar: () => void; children: ReactNode };

/** Caixa suspensa central, com fundo escurecido. Fecha no X, no Esc ou clicando fora. */
export function Modal({ titulo, subtitulo, estreito, aoFechar, children }: Props) {
  useEffect(() => {
    const aoTeclar = (evento: KeyboardEvent) => evento.key === "Escape" && aoFechar();
    window.addEventListener("keydown", aoTeclar);
    return () => window.removeEventListener("keydown", aoTeclar);
  }, [aoFechar]);

  return (
    <div
      role="presentation"
      // mousedown no próprio fundo: soltar o mouse fora depois de selecionar um texto não fecha.
      onMouseDown={(evento) => evento.target === evento.currentTarget && aoFechar()}
      className="fixed inset-0 z-20 flex items-center justify-center bg-black/40 p-4"
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby="titulo-modal"
        className={`aparecer max-h-full w-full overflow-y-auto rounded-2xl bg-(--cartao) p-7 shadow-xl ${estreito ? "max-w-md" : "max-w-2xl"}`}
      >
        <div className="flex items-center justify-between">
          <h2 id="titulo-modal" className="text-xl font-semibold tracking-tight">
            {titulo}
          </h2>
          <button type="button" aria-label="Fechar" onClick={aoFechar} className="text-(--apagado) hover:text-(--texto)">
            <Icone nome="fechar" />
          </button>
        </div>
        {subtitulo && <p className="mt-1 text-[13px] text-(--apagado)">{subtitulo}</p>}
        <div className="mt-5">{children}</div>
      </div>
    </div>
  );
}
