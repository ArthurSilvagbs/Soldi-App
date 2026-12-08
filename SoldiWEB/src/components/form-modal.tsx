import { useState, type FormEvent, type ReactNode } from "react";
import { mensagemDeErro } from "./campo";
import { Modal } from "./modal";

const BOTAO_CANCELAR = "rounded-xl bg-(--suave) px-4 py-2.5 text-sm font-semibold hover:brightness-95";
const BOTAO_CONFIRMAR = "rounded-xl px-4 py-2.5 text-sm font-semibold text-white hover:brightness-110 disabled:opacity-60";

type Props = {
  titulo: string;
  subtitulo?: string;
  acao: string;
  /** Pinta o botão principal de vermelho (exclusão). */
  perigo?: boolean;
  enviar: () => Promise<unknown>;
  aoConcluir: () => void;
  aoFechar: () => void;
  children: ReactNode;
};

/** Padrão de todo formulário em modal: título, subtítulo, campos (um por linha) e os botões. */
export function FormModal({ titulo, subtitulo, acao, perigo, enviar, aoConcluir, aoFechar, children }: Props) {
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function aoEnviar(evento: FormEvent) {
    evento.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      await enviar();
      aoConcluir();
      aoFechar();
    } catch (falha) {
      setErro(mensagemDeErro(falha));
      setEnviando(false);
    }
  }

  return (
    <Modal titulo={titulo} subtitulo={subtitulo} aoFechar={aoFechar}>
      <form onSubmit={aoEnviar} className="space-y-4">
        {children}
        {erro && (
          <p role="alert" className="text-[13px] text-(--ruim)">
            {erro}
          </p>
        )}
        <div className="flex justify-end gap-3 pt-1">
          <button type="button" onClick={aoFechar} className={BOTAO_CANCELAR}>
            Cancelar
          </button>
          <button type="submit" disabled={enviando} className={`${BOTAO_CONFIRMAR} ${perigo ? "bg-(--ruim)" : "bg-(--destaque)"}`}>
            {enviando ? "Aguarde..." : acao}
          </button>
        </div>
      </form>
    </Modal>
  );
}
