import { createContext, useState, type FormEvent } from "react";
import { camposDoErro, mensagemDeErro } from "@/lib/erros";

type Erros = Record<string, string>;

export const ContextoDeErros = createContext<{ erros: Erros; limpar: (nome: string) => void }>({
  erros: {},
  limpar: () => {},
});

type Elemento = HTMLInputElement | HTMLSelectElement;

function textoDaValidade(elemento: Elemento) {
  const { validity } = elemento;
  if (validity.valueMissing) return "Preencha este campo.";
  if (validity.typeMismatch) return "Digite um e-mail válido.";
  if (validity.tooShort) return `Use pelo menos ${(elemento as HTMLInputElement).minLength} caracteres.`;
  return "Confira este campo.";
}

function problemasDoFormulario(formulario: HTMLFormElement) {
  const problemas: Erros = {};

  for (const elemento of Array.from(formulario.elements) as Elemento[]) {
    if (!elemento.name || elemento.validity.valid) continue;
    problemas[elemento.name] ??= textoDaValidade(elemento);
  }

  return problemas;
}

function focar(formulario: HTMLFormElement, nome: string) {
  formulario.querySelector<HTMLElement>(`[name="${CSS.escape(nome)}"]`)?.focus();
}

export function useEnvio(enviar: () => Promise<unknown>, aoSucesso: () => void) {
  const [erro, setErro] = useState("");
  const [erros, setErros] = useState<Erros>({});
  const [enviando, setEnviando] = useState(false);

  function limpar(nome: string) {
    setErros((atual) => (nome in atual ? Object.fromEntries(Object.entries(atual).filter(([chave]) => chave !== nome)) : atual));
  }

  async function aoEnviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    const formulario = evento.currentTarget;
    setErro("");

    const problemas = problemasDoFormulario(formulario);
    setErros(problemas);
    const primeiro = Array.from(formulario.elements, (elemento) => (elemento as Elemento).name).find((nome) => nome in problemas);
    if (primeiro) {
      focar(formulario, primeiro);
      return;
    }

    setEnviando(true);
    try {
      await enviar();
      aoSucesso();
    } catch (falha) {
      const nomes = new Set(Array.from(formulario.elements, (elemento) => (elemento as Elemento).name));
      const campos = Object.entries(camposDoErro(falha));
      const nosCampos = Object.fromEntries(campos.filter(([nome]) => nomes.has(nome)));
      const sobras = campos.filter(([nome]) => !nomes.has(nome)).map(([, mensagem]) => mensagem);

      setErros(nosCampos);
      setErro(sobras.length > 0 ? sobras.join(" ") : campos.length > 0 ? "" : mensagemDeErro(falha));
      setEnviando(false);

      const primeiroComErro = Array.from(nomes).find((nome) => nome in nosCampos);
      if (primeiroComErro) focar(formulario, primeiroComErro);
    }
  }

  return { erro, erros, enviando, aoEnviar, limpar };
}
