"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { Campo, CampoLista, CampoReais } from "@/components/campo";
import { ErroComRetentativa } from "@/components/erro-com-retentativa";
import { FormModal } from "@/components/form-modal";
import { PaginaCadastro } from "@/components/pagina-cadastro";
import type { Coluna } from "@/components/tabela";
import { categoriaGetAll, gastoDeleteById, gastoGetAll, gastoPost, gastoPutById } from "@/lib/api";
import { mensagemDeErro } from "@/lib/erros";
import type { Pagina } from "@/lib/pagina";
import { dataCompleta, reais } from "../formatar";
import type { Categoria, Gasto } from "../tipos";

type GastoNaLista = Gasto & { nomeCategoria: string };

const COLUNAS: Coluna<GastoNaLista>[] = [
  {
    titulo: "Descrição",
    valor: (gasto) => (
      <span className="block max-w-sm truncate" title={gasto.descricao}>
        {gasto.descricao}
      </span>
    ),
  },
  { titulo: "Categoria", valor: (gasto) => gasto.nomeCategoria },
  { titulo: "Valor", valor: (gasto) => reais(gasto.valor) },
  { titulo: "Data", valor: (gasto) => dataCompleta(gasto.data) },
];

/** O gasto vem da API só com o id da categoria; o nome é buscado na lista de categorias. */
async function listarGastos(pagina: number, tamanho: number): Promise<Pagina<GastoNaLista>> {
  const [gastos, categorias]: [Pagina<Gasto>, Categoria[]] = await Promise.all([gastoGetAll(pagina, tamanho), categoriaGetAll()]);
  const nomes = new Map(categorias.map((categoria) => [categoria.idCategoria, categoria.nome]));
  return {
    ...gastos,
    itens: gastos.itens.map((gasto) => ({ ...gasto, nomeCategoria: nomes.get(gasto.idCategoria) ?? "-" })),
  };
}

export default function GastosPage() {
  return (
    <PaginaCadastro<GastoNaLista>
      titulo="Gastos"
      descricao="Acompanhe e organize suas despesas."
      tituloLista="Seus gastos"
      textoNovo="Novo gasto"
      textoVazio="Nenhum gasto cadastrado."
      tituloExclusao="Excluir gasto"
      colunas={COLUNAS}
      listar={listarGastos}
      paginado
      excluir={(gasto) => gastoDeleteById(gasto.idGasto)}
      chave={(gasto) => gasto.idGasto}
      nomeDe={(gasto) => gasto.descricao}
      formulario={(props) => <FormGasto {...props} />}
    />
  );
}

type PropsForm = { item?: Gasto; aoConcluir: () => void; aoFechar: () => void };

function FormGasto({ item, aoConcluir, aoFechar }: PropsForm) {
  const [descricao, setDescricao] = useState(item?.descricao ?? "");
  const [idCategoria, setIdCategoria] = useState(item?.idCategoria ?? "");
  const [centavos, setCentavos] = useState(item ? Math.round(item.valor * 100) : 0);
  // Gasto novo já vem com hoje. O formato "sv-SE" é AAAA-MM-DD no fuso local (toISOString usaria UTC).
  const [data, setData] = useState(() => item?.data ?? new Date().toLocaleDateString("sv-SE"));
  const [categorias, setCategorias] = useState<Categoria[] | null>(null);
  const [erroCategorias, setErroCategorias] = useState("");

  const carregarCategorias = () =>
    categoriaGetAll()
      .then((lista: Categoria[]) => setCategorias(lista.toSorted((a, b) => a.nome.localeCompare(b.nome, "pt-BR"))))
      .catch((falha) => setErroCategorias(mensagemDeErro(falha)));

  useEffect(() => {
    carregarCategorias();
  }, []);

  function salvar() {
    const dados = { idCategoria, descricao, valor: centavos / 100, data };
    return item ? gastoPutById(item.idGasto, dados) : gastoPost(dados);
  }

  return (
    <FormModal
      titulo={item ? "Editar gasto" : "Cadastrar gasto"}
      subtitulo={item ? "Atualize os dados do gasto." : "Informe o valor, a data e a categoria."}
      acao={item ? "Salvar" : "Cadastrar"}
      enviar={salvar}
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      <div className="sm:col-span-2">
        <Campo rotulo="Descrição" name="descricao" autoFocus maxLength={255} value={descricao} onChange={(e) => setDescricao(e.target.value)} />
      </div>
      <div className="space-y-4">
        <CampoLista rotulo="Categoria" name="idCategoria" vazio="Selecione" value={idCategoria} onChange={(e) => setIdCategoria(e.target.value)}>
          {categorias?.map((categoria) => (
            <option key={categoria.idCategoria} value={categoria.idCategoria}>
              {categoria.nome}
            </option>
          ))}
        </CampoLista>
        {erroCategorias && (
          <ErroComRetentativa
            mensagem={erroCategorias}
            aoTentar={() => {
              setErroCategorias("");
              carregarCategorias();
            }}
          />
        )}
        {categorias?.length === 0 && (
          <p className="text-[13px] text-(--apagado)">
            Você ainda não tem categorias.{" "}
            <Link href="/dash/categorias" className="font-semibold text-(--destaque-texto) underline">
              Cadastre uma primeiro
            </Link>
            .
          </p>
        )}
      </div>
      <CampoReais rotulo="Valor" nome="valor" centavos={centavos} aoMudar={setCentavos} />
      <Campo rotulo="Data" name="data" type="date" value={data} onChange={(e) => setData(e.target.value)} />
    </FormModal>
  );
}
