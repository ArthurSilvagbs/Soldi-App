"use client";

import { useEffect, useRef, useState } from "react";

const DURACAO = 1100;

/** Conta do valor que está na tela até o novo valor. Na primeira vez, parte do zero. */
function useContagem(alvo: number) {
  const [valor, setValor] = useState(0);
  const naTela = useRef(0);

  useEffect(() => {
    const inicio = naTela.current;
    const semMovimento = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    let comeco: number | null = null;
    let quadro = requestAnimationFrame(function passo(agora) {
      comeco ??= agora;
      const progresso = semMovimento ? 1 : Math.min((agora - comeco) / DURACAO, 1);
      // Começa rápido e desacelera no final.
      naTela.current = inicio + (alvo - inicio) * (1 - (1 - progresso) ** 3);
      setValor(naTela.current);
      if (progresso < 1) quadro = requestAnimationFrame(passo);
    });
    return () => cancelAnimationFrame(quadro);
  }, [alvo]);

  return valor;
}

export function Numero({ valor, formatar }: { valor: number; formatar: (n: number) => string }) {
  const atual = useContagem(valor);
  return <span className="tabular-nums">{formatar(atual)}</span>;
}
