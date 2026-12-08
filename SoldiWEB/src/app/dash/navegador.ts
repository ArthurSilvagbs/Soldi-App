import { useSyncExternalStore } from "react";

// O que fica guardado no navegador. No servidor não há localStorage, por isso cada hook diz o que valer lá.

const MUDOU_TEMA = "soldi:tema";

function observarTema(avisar: () => void) {
  window.addEventListener(MUDOU_TEMA, avisar);
  return () => window.removeEventListener(MUDOU_TEMA, avisar);
}

export type Tema = "claro" | "escuro";

export function useTema() {
  const tema = useSyncExternalStore<Tema>(
    observarTema,
    () => (localStorage.getItem("tema") === "escuro" ? "escuro" : "claro"),
    () => "claro",
  );

  function mudarTema(novo: Tema) {
    localStorage.setItem("tema", novo);
    window.dispatchEvent(new Event(MUDOU_TEMA));
  }

  return [tema, mudarTema] as const;
}

const semAviso = () => () => {};

/** null enquanto ainda não dá para saber (no servidor); depois, se há uma sessão guardada. */
export function useTemSessao() {
  return useSyncExternalStore<boolean | null>(
    semAviso,
    () => localStorage.getItem("refreshToken") !== null,
    () => null,
  );
}
