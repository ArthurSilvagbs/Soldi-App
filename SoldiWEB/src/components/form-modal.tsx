import type { ReactNode } from "react";
import { MensagemDeErro } from "./campo";
import { ContextoDeErros, useEnvio } from "./envio";
import { Modal } from "./modal";

const BOTAO_CANCELAR = "rounded-xl bg-(--suave) px-4 py-2.5 text-sm font-semibold hover:brightness-95";
const BOTAO_CONFIRMAR = "rounded-xl px-4 py-2.5 text-sm font-semibold text-white hover:brightness-110 disabled:opacity-60";

type Props = {
  titulo: string;
  subtitulo?: string;
  acao: string;
  voltar?: string;
  /** Pinta o botão principal de vermelho (exclusão). */
  perigo?: boolean;
  estreito?: boolean;
  enviar: () => Promise<unknown>;
  aoConcluir: () => void;
  aoFechar: () => void;
  children: ReactNode;
};

export function FormModal({ titulo, subtitulo, acao, voltar = "Cancelar", perigo, estreito = perigo, enviar, aoConcluir, aoFechar, children }: Props) {
  const { erro, erros, enviando, aoEnviar, limpar } = useEnvio(enviar, () => {
    aoConcluir();
    aoFechar();
  });

  return (
    <Modal titulo={titulo} subtitulo={subtitulo} estreito={estreito} aoFechar={aoFechar}>
      <ContextoDeErros.Provider value={{ erros, limpar }}>
        <form onSubmit={aoEnviar} noValidate className="grid gap-4 sm:grid-cols-2">
          {children}
          {erro && (
            <div className="sm:col-span-2">
              <MensagemDeErro>{erro}</MensagemDeErro>
            </div>
          )}
          <div className="flex justify-end gap-3 pt-1 sm:col-span-2">
            <button type="button" onClick={aoFechar} className={BOTAO_CANCELAR}>
              {voltar}
            </button>
            <button type="submit" disabled={enviando} className={`${BOTAO_CONFIRMAR} ${perigo ? "bg-(--ruim)" : "bg-(--destaque)"}`}>
              {enviando ? "Aguarde..." : acao}
            </button>
          </div>
        </form>
      </ContextoDeErros.Provider>
    </Modal>
  );
}
