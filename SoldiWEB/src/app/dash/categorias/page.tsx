"use client";

import { useState } from "react";
import { Campo } from "@/components/campo";
import { FormModal } from "@/components/form-modal";
import { PaginaCadastro } from "@/components/pagina-cadastro";
import type { Coluna } from "@/components/tabela";
import { categoriaDeleteById, categoriaGetAll, categoriaPost, categoriaPutById } from "@/lib/api";
import { paginaUnica } from "@/lib/pagina";
import type { Categoria } from "../tipos";

const COLUNAS: Coluna<Categoria>[] = [{ titulo: "Nome", valor: (categoria) => categoria.nome }];

/** A API não garante ordem: sem isso, a categoria editada pula de lugar. */
async function listarCategorias() {
  const lista: Categoria[] = await categoriaGetAll();
  return paginaUnica(lista.toSorted((a, b) => a.nome.localeCompare(b.nome, "pt-BR")));
}

export default function CategoriasPage() {
  return (
    <PaginaCadastro<Categoria>
      titulo="Categorias"
      descricao="Organize seus gastos por categoria."
      tituloLista="Suas categorias"
      textoNovo="Nova categoria"
      textoVazio="Nenhuma categoria cadastrada."
      tituloExclusao="Excluir categoria"
      colunas={COLUNAS}
      listar={listarCategorias}
      excluir={(categoria) => categoriaDeleteById(categoria.idCategoria)}
      chave={(categoria) => categoria.idCategoria}
      nomeDe={(categoria) => categoria.nome}
      formulario={(props) => <FormCategoria {...props} />}
    />
  );
}

type PropsForm = { item?: Categoria; aoConcluir: () => void; aoFechar: () => void };

function FormCategoria({ item, aoConcluir, aoFechar }: PropsForm) {
  const [nome, setNome] = useState(item?.nome ?? "");

  return (
    <FormModal
      titulo={item ? "Editar categoria" : "Cadastrar categoria"}
      subtitulo={item ? "Atualize o nome da categoria." : "Informe o nome da categoria."}
      acao={item ? "Salvar" : "Cadastrar"}
      enviar={() => (item ? categoriaPutById(item.idCategoria, nome) : categoriaPost(nome))}
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      <div className="sm:col-span-2">
        <Campo rotulo="Nome" name="nome" autoFocus maxLength={255} value={nome} onChange={(e) => setNome(e.target.value)} />
      </div>
    </FormModal>
  );
}
