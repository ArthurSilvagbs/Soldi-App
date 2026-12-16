import { useCallback, useEffect, useState, type ReactNode } from "react";
import { CARTAO } from "@/app/dash/cartoes";
import { Icone } from "@/app/dash/icones";
import { TAMANHO_PADRAO, type Pagina } from "@/lib/pagina";
import { Aviso } from "./aviso";
import { mensagemDeErro } from "@/lib/erros";
import { ErroComRetentativa } from "./erro-com-retentativa";
import { FormModal } from "./form-modal";
import { Paginacao } from "./paginacao";
import { Tabela, type Coluna } from "./tabela";

const BOTAO_ICONE = "grid size-9 place-items-center rounded-lg hover:bg-(--destaque-fundo)";

type PropsFormulario<T> = {
  /** Vem preenchido na edição e vazio no cadastro. */
  item?: T;
  aoConcluir: () => void;
  aoFechar: () => void;
};

type Props<T> = {
  titulo: string;
  descricao: string;
  tituloLista: string;
  textoNovo: string;
  textoVazio: string;
  tituloExclusao: string;
  colunas: Coluna<T>[];
  listar: (pagina: number, tamanho: number) => Promise<Pagina<T>>;
  /** Mostra a barra de página e tamanho; sem ela, a lista vem inteira (como as categorias). */
  paginado?: boolean;
  excluir: (item: T) => Promise<unknown>;
  chave: (item: T) => string;
  nomeDe: (item: T) => string;
  formulario: (props: PropsFormulario<T>) => ReactNode;
};

/** Tela de cadastro: cabeçalho com botão de novo, tabela e os modais de cadastrar, editar e excluir. */
export function PaginaCadastro<T>(props: Props<T>) {
  const { colunas, listar, paginado, excluir, chave, nomeDe, formulario } = props;
  const [dados, setDados] = useState<Pagina<T> | null>(null);
  const [pagina, setPagina] = useState(1);
  const [tamanho, setTamanho] = useState(TAMANHO_PADRAO);
  // Sobe a cada salvar, excluir ou tentar de novo, para o effect buscar outra vez.
  const [recarga, setRecarga] = useState(0);
  const [buscaDosDados, setBuscaDosDados] = useState("");
  const [erroLista, setErroLista] = useState("");
  const [cadastrando, setCadastrando] = useState(false);
  const [emEdicao, setEmEdicao] = useState<T | null>(null);
  const [emExclusao, setEmExclusao] = useState<T | null>(null);
  const [aviso, setAviso] = useState<{ texto: string } | null>(null);
  const esconderAviso = useCallback(() => setAviso(null), []);
  const busca = `${pagina}-${tamanho}-${recarga}`;

  useEffect(() => {
    // Ignora a resposta atrasada de uma página que já mudou.
    let valendo = true;
    listar(pagina, tamanho)
      .then((resposta) => {
        if (!valendo) return;
        // Excluiu o último item da última página: volta uma, em vez de mostrar página vazia.
        if (resposta.itens.length === 0 && pagina > 1) {
          setPagina(Math.min(pagina - 1, Math.max(resposta.totalPaginas, 1)));
          return;
        }
        setDados(resposta);
        setBuscaDosDados(`${pagina}-${tamanho}-${recarga}`);
        setErroLista("");
      })
      .catch((falha) => valendo && setErroLista(mensagemDeErro(falha)));
    return () => {
      valendo = false;
    };
  }, [listar, pagina, tamanho, recarga]);

  /** Depois de salvar ou excluir: avisa e recarrega a tabela. */
  const concluir = (texto: string) => () => {
    setAviso({ texto });
    setRecarga((atual) => atual + 1);
  };

  function mudarTamanho(novoTamanho: number) {
    setTamanho(novoTamanho);
    setPagina(1);
  }

  const itens = dados?.itens ?? [];
  const carregando = dados === null && !erroLista;
  const atualizando = dados !== null && buscaDosDados !== busca;

  return (
    <>
      <header className="surgir flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-3xl font-semibold tracking-tight">{props.titulo}</h1>
          <p className="mt-2 text-[15px] text-(--apagado)">{props.descricao}</p>
        </div>
        <button
          type="button"
          onClick={() => setCadastrando(true)}
          className="rounded-xl bg-(--destaque) px-4 py-2.5 text-sm font-semibold text-white hover:brightness-110"
        >
          {props.textoNovo}
        </button>
      </header>

      <section className={`${CARTAO} surgir mt-6 p-5`} aria-label={props.tituloLista}>
        <h2 className="font-semibold">{props.tituloLista}</h2>

        {carregando ? (
          <p className="mt-4 text-[13px] text-(--apagado)">Carregando...</p>
        ) : erroLista ? (
          <ErroComRetentativa
            className="mt-4"
            mensagem={erroLista}
            aoTentar={() => {
              setErroLista("");
              setRecarga((atual) => atual + 1);
            }}
          />
        ) : itens.length === 0 ? (
          <p className="mt-4 text-[13px] text-(--apagado)">{props.textoVazio}</p>
        ) : (
          <div className={`mt-3 transition-opacity ${atualizando ? "opacity-60" : ""}`} aria-busy={atualizando}>
            <Tabela
              colunas={colunas}
              itens={itens}
              chave={chave}
              acoes={(item) => (
                <>
                  <button
                    type="button"
                    aria-label={`Editar ${nomeDe(item)}`}
                    title="Editar"
                    onClick={() => setEmEdicao(item)}
                    className={BOTAO_ICONE}
                  >
                    <Icone nome="lapis" />
                  </button>
                  <button
                    type="button"
                    aria-label={`Excluir ${nomeDe(item)}`}
                    title="Excluir"
                    onClick={() => setEmExclusao(item)}
                    className={`${BOTAO_ICONE} text-(--ruim)`}
                  >
                    <Icone nome="lixeira" />
                  </button>
                </>
              )}
            />
            {paginado && dados && (
              <Paginacao pagina={dados} tamanho={tamanho} aoMudarPagina={setPagina} aoMudarTamanho={mudarTamanho} />
            )}
          </div>
        )}
      </section>

      {cadastrando && formulario({ aoConcluir: concluir("Salvo"), aoFechar: () => setCadastrando(false) })}

      {emEdicao && formulario({ item: emEdicao, aoConcluir: concluir("Salvo"), aoFechar: () => setEmEdicao(null) })}

      {emExclusao && (
        <FormModal
          titulo={props.tituloExclusao}
          acao="Excluir"
          perigo
          enviar={() => excluir(emExclusao)}
          aoConcluir={concluir("Excluído")}
          aoFechar={() => setEmExclusao(null)}
        >
          <p className="text-sm break-words sm:col-span-2">
            Excluir <strong>{nomeDe(emExclusao)}</strong>? Esta ação não pode ser desfeita.
          </p>
        </FormModal>
      )}

      <Aviso aviso={aviso} aoSumir={esconderAviso} />
    </>
  );
}
