"use client";

import { useState } from "react";
import { Campo, CampoMesAno, CampoReais } from "@/components/campo";
import { FormModal } from "@/components/form-modal";
import { PaginaCadastro } from "@/components/pagina-cadastro";
import type { Coluna } from "@/components/tabela";
import { rendaDeleteById, rendaGetAll, rendaPost, rendaPutById } from "@/lib/api";
import { mesAno, reais } from "../formatar";
import type { Renda } from "../tipos";

const COLUNAS: Coluna<Renda>[] = [
  { titulo: "Nome", valor: (renda) => renda.nome },
  {
    titulo: "Descrição",
    valor: (renda) => (
      <span className="block max-w-sm truncate" title={renda.descricao}>
        {renda.descricao}
      </span>
    ),
  },
  { titulo: "Valor líquido", valor: (renda) => reais(renda.valorLiquido) },
  { titulo: "Mês de referência", valor: (renda) => mesAno(renda.mesReferencia) },
];

export default function RendaPage() {
  return (
    <PaginaCadastro<Renda>
      titulo="Renda"
      descricao="Registre o que entra em cada mês."
      tituloLista="Suas rendas"
      textoNovo="Nova renda"
      textoVazio="Nenhuma renda cadastrada ainda."
      tituloExclusao="Excluir renda"
      colunas={COLUNAS}
      listar={rendaGetAll}
      paginado
      excluir={(renda) => rendaDeleteById(renda.idRenda)}
      chave={(renda) => renda.idRenda}
      nomeDe={(renda) => renda.nome}
      formulario={(props) => <FormRenda {...props} />}
    />
  );
}

type PropsForm = { item?: Renda; aoConcluir: () => void; aoFechar: () => void };

function FormRenda({ item, aoConcluir, aoFechar }: PropsForm) {
  const [nome, setNome] = useState(item?.nome ?? "");
  const [descricao, setDescricao] = useState(item?.descricao ?? "");
  const [centavos, setCentavos] = useState(item ? Math.round(item.valorLiquido * 100) : 0);
  // A API usa a data completa ("2026-12-01"), sempre no dia 1; aqui o ano e o mês ficam separados.
  const [anoInicial = "", mesInicial = ""] = item?.mesReferencia.split("-") ?? [];
  const [mes, setMes] = useState(mesInicial);
  const [ano, setAno] = useState(anoInicial);

  function salvar() {
    const dados = { nome, descricao, valorLiquido: centavos / 100, mesReferencia: `${ano}-${mes}-01` };
    return item ? rendaPutById(item.idRenda, dados) : rendaPost(dados);
  }

  return (
    <FormModal
      titulo={item ? "Editar renda" : "Cadastrar renda"}
      subtitulo={item ? "Altere os dados desta renda." : "Informe o valor líquido, já com os descontos."}
      acao={item ? "Salvar" : "Cadastrar"}
      enviar={salvar}
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      <Campo rotulo="Nome" name="nome" autoFocus maxLength={50} value={nome} onChange={(e) => setNome(e.target.value)} />
      <Campo rotulo="Descrição" name="descricao" maxLength={255} value={descricao} onChange={(e) => setDescricao(e.target.value)} />
      <CampoReais rotulo="Valor líquido (R$)" nome="valorLiquido" centavos={centavos} aoMudar={setCentavos} />
      <CampoMesAno rotulo="Mês de referência" nome="mesReferencia" mes={mes} ano={ano} aoMudarMes={setMes} aoMudarAno={setAno} />
    </FormModal>
  );
}
