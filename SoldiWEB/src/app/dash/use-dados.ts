import { useEffect, useState } from "react";
import { mensagemDeErro } from "@/lib/erros";

/** Busca algo na API e busca de novo quando a função muda (ex.: trocou o ano). Memorize-a com useCallback. */
export function useDados<T>(buscar: () => Promise<T>) {
  const [estado, setEstado] = useState<{ dados?: T; erro?: string }>({});
  const [tentativa, setTentativa] = useState(0);

  useEffect(() => {
    let valendo = true;
    buscar()
      .then((dados) => valendo && setEstado({ dados }))
      .catch((falha) => valendo && setEstado({ erro: mensagemDeErro(falha) }));
    // Ignora a resposta atrasada de um filtro que já mudou.
    return () => {
      valendo = false;
    };
  }, [buscar, tentativa]);

  function recarregar() {
    setEstado({});
    setTentativa((atual) => atual + 1);
  }

  const atualizar = () => setTentativa((atual) => atual + 1);

  return { ...estado, recarregar, atualizar };
}
