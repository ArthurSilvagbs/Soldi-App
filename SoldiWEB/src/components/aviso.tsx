import { useEffect } from "react";

const DURACAO = 3000;

/** Confirmação curta que some sozinha. Passe um objeto novo a cada ação para o tempo recomeçar. */
export function Aviso({ aviso, aoSumir }: { aviso: { texto: string } | null; aoSumir: () => void }) {
  useEffect(() => {
    if (!aviso) return;
    const espera = setTimeout(aoSumir, DURACAO);
    return () => clearTimeout(espera);
  }, [aviso, aoSumir]);

  return (
    // A região fica sempre na tela para o leitor de tela anunciar o texto quando ele entrar.
    <div role="status" className="pointer-events-none fixed inset-x-0 bottom-24 z-30 flex justify-center px-4 md:bottom-8">
      {aviso && (
        <p className="surgir rounded-full bg-(--texto) px-5 py-2.5 text-sm font-semibold text-(--cartao) shadow-xl">✓ {aviso.texto}</p>
      )}
    </div>
  );
}
