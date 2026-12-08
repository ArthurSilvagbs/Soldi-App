"use client";

import { useEffect, useState, type FormEvent } from "react";
import { Campo, Detalhe, mensagemDeErro } from "@/components/campo";
import { Modal } from "@/components/modal";
import { categoriaGetAll, categoriaPost } from "@/lib/api";
import { CARTAO } from "../cartoes";
import type { Categoria } from "../tipos";

export default function CategoriasPage() {
  const [categorias, setCategorias] = useState<Categoria[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erroLista, setErroLista] = useState("");
  const [formAberto, setFormAberto] = useState(false);

  useEffect(() => {
    buscarCategorias();
  }, []);

  async function buscarCategorias() {
    try {
      setCategorias(await categoriaGetAll());
    } catch (falha) {
      setErroLista(mensagemDeErro(falha));
    } finally {
      setCarregando(false);
    }
  }

  return (
    <>
      <header className="surgir flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-3xl font-semibold tracking-tight">Categorias</h1>
          <p className="mt-2 text-[15px] text-(--apagado)">Organize seus gastos por categoria.</p>
        </div>
        <button
          type="button"
          onClick={() => setFormAberto(true)}
          className="rounded-xl bg-(--destaque) px-4 py-2.5 text-sm font-semibold text-white hover:brightness-110"
        >
          Nova categoria
        </button>
      </header>

      <section className={`${CARTAO} surgir mt-6 p-5`} aria-labelledby="titulo-lista-categorias">
        <h2 id="titulo-lista-categorias" className="font-semibold">
          Suas categorias
        </h2>

        {carregando ? (
          <p className="mt-4 text-[13px] text-(--apagado)">Carregando...</p>
        ) : erroLista ? (
          <p role="alert" className="mt-4 text-[13px] text-(--ruim)">
            {erroLista}
          </p>
        ) : categorias.length === 0 ? (
          <p className="mt-4 text-[13px] text-(--apagado)">Nenhuma categoria cadastrada ainda.</p>
        ) : (
          <ul className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {categorias.map((categoria) => (
              <li key={categoria.idCategoria}>
                <Detalhe rotulo="Nome" valor={categoria.nome} />
              </li>
            ))}
          </ul>
        )}
      </section>

      {formAberto && <NovaCategoria aoCriar={buscarCategorias} aoFechar={() => setFormAberto(false)} />}
    </>
  );
}

function NovaCategoria({ aoCriar, aoFechar }: { aoCriar: () => void; aoFechar: () => void }) {
  const [nome, setNome] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function criarCategoria(evento: FormEvent) {
    evento.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      await categoriaPost(nome);
      aoCriar();
      aoFechar();
    } catch (falha) {
      setErro(mensagemDeErro(falha));
      setEnviando(false);
    }
  }

  return (
    <Modal titulo="Cadastrar categoria" aoFechar={aoFechar}>
      <form onSubmit={criarCategoria} className="space-y-4">
        <Campo rotulo="Nome" autoFocus maxLength={255} value={nome} onChange={(e) => setNome(e.target.value)} />
        {erro && (
          <p role="alert" className="text-[13px] text-(--ruim)">
            {erro}
          </p>
        )}
        <div className="flex justify-end gap-3">
          <button
            type="button"
            onClick={aoFechar}
            className="rounded-xl bg-(--suave) px-4 py-2.5 text-sm font-semibold hover:brightness-95"
          >
            Cancelar
          </button>
          <button
            type="submit"
            disabled={enviando}
            className="rounded-xl bg-(--destaque) px-4 py-2.5 text-sm font-semibold text-white hover:brightness-110 disabled:opacity-60"
          >
            {enviando ? "Aguarde..." : "Cadastrar"}
          </button>
        </div>
      </form>
    </Modal>
  );
}
