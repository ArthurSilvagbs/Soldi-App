import { useEffect, useState } from "react";
import { mensagemDeErro } from "@/components/campo";

/** Busca algo na API e busca de novo quando a função muda (ex.: trocou o ano). Memorize-a com useCallback. */
export function useDados<T>(buscar: () => Promise<T>) {
  const [estado, setEstado] = useState<{ dados?: T; erro?: string }>({});

  useEffect(() => {
    let valendo = true;
    buscar()
      .then((dados) => valendo && setEstado({ dados }))
      .catch((falha) => valendo && setEstado({ erro: mensagemDeErro(falha) }));
    // Ignora a resposta atrasada de um filtro que já mudou.
    return () => {
      valendo = false;
    };
  }, [buscar]);

  return estado;
}
