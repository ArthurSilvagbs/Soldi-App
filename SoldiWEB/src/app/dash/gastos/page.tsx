"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { Campo, CampoLista, CampoReais, mensagemDeErro } from "@/components/campo";
import { FormModal } from "@/components/form-modal";
import { PaginaCadastro } from "@/components/pagina-cadastro";
import type { Coluna } from "@/components/tabela";
import { categoriaGetAll, gastoDeleteById, gastoGetAll, gastoPost, gastoPutById } from "@/lib/api";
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
async function listarGastos(): Promise<GastoNaLista[]> {
  const [gastos, categorias]: [Gasto[], Categoria[]] = await Promise.all([gastoGetAll(), categoriaGetAll()]);
  const nomes = new Map(categorias.map((categoria) => [categoria.idCategoria, categoria.nome]));
  return gastos.map((gasto) => ({ ...gasto, nomeCategoria: nomes.get(gasto.idCategoria) ?? "-" }));
}

export default function GastosPage() {
  return (
    <PaginaCadastro<GastoNaLista>
      titulo="Gastos"
      descricao="Registre para onde o dinheiro está indo."
      tituloLista="Seus gastos"
      textoNovo="Novo gasto"
      textoVazio="Nenhum gasto cadastrado ainda."
      tituloExclusao="Excluir gasto"
      colunas={COLUNAS}
      listar={listarGastos}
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

  useEffect(() => {
    categoriaGetAll()
      .then((lista: Categoria[]) => setCategorias(lista.toSorted((a, b) => a.nome.localeCompare(b.nome, "pt-BR"))))
      .catch((falha) => setErroCategorias(mensagemDeErro(falha)));
  }, []);

  function salvar() {
    const dados = { idCategoria, descricao, valor: centavos / 100, data };
    return item ? gastoPutById(item.idGasto, dados) : gastoPost(dados);
  }

  return (
    <FormModal
      titulo={item ? "Editar gasto" : "Cadastrar gasto"}
      subtitulo={item ? "Altere os dados deste gasto." : "Informe o que foi pago e em qual categoria entra."}
      acao={item ? "Salvar" : "Cadastrar"}
      enviar={salvar}
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      <Campo rotulo="Descrição" autoFocus maxLength={255} value={descricao} onChange={(e) => setDescricao(e.target.value)} />
      <CampoLista rotulo="Categoria" vazio="Selecione" value={idCategoria} onChange={(e) => setIdCategoria(e.target.value)}>
        {categorias?.map((categoria) => (
          <option key={categoria.idCategoria} value={categoria.idCategoria}>
            {categoria.nome}
          </option>
        ))}
      </CampoLista>
      {erroCategorias && (
        <p role="alert" className="text-[13px] text-(--ruim)">
          {erroCategorias}
        </p>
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
      <CampoReais rotulo="Valor (R$)" centavos={centavos} aoMudar={setCentavos} />
      <Campo rotulo="Data" type="date" value={data} onChange={(e) => setData(e.target.value)} />
    </FormModal>
  );
}
