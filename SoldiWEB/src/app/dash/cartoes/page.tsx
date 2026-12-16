"use client";

import Link from "next/link";
import { useState } from "react";
import { Campo, CampoLista, CampoReais } from "@/components/campo";
import { FormModal } from "@/components/form-modal";
import { PaginaCadastro } from "@/components/pagina-cadastro";
import type { Coluna } from "@/components/tabela";
import { cartaoDeleteById, cartaoGetAll, cartaoPost, cartaoPutById } from "@/lib/api";
import { paginaUnica } from "@/lib/pagina";
import { reais } from "../formatar";
import type { Cartao } from "../tipos";
import { CampoCor, COR_PADRAO } from "./campo-cor";

const DIAS = Array.from({ length: 31 }, (_, i) => i + 1);

const COLUNAS: Coluna<Cartao>[] = [
  {
    titulo: "Nome",
    valor: (cartao) => (
      <Link href={`/dash/cartoes/${cartao.idCartao}`} className="inline-flex items-center gap-2.5 font-semibold text-(--destaque-texto) hover:underline">
        <span aria-hidden="true" className="h-4 w-6 rounded-sm" style={{ background: cartao.cor }} />
        {cartao.nome}
      </Link>
    ),
  },
  { titulo: "Limite", valor: (cartao) => reais(cartao.limite) },
  { titulo: "Fechamento", valor: (cartao) => `Dia ${cartao.diaFechamento}` },
  { titulo: "Vencimento", valor: (cartao) => `Dia ${cartao.diaVencimento}` },
];

const listarCartoes = async () => paginaUnica(await cartaoGetAll());

export default function CartoesPage() {
  return (
    <PaginaCadastro<Cartao>
      titulo="Cartões"
      descricao="Gerencie seus cartões de crédito."
      tituloLista="Seus cartões"
      textoNovo="Novo cartão"
      textoVazio="Nenhum cartão cadastrado."
      tituloExclusao="Excluir cartão"
      colunas={COLUNAS}
      listar={listarCartoes}
      excluir={(cartao) => cartaoDeleteById(cartao.idCartao)}
      chave={(cartao) => cartao.idCartao}
      nomeDe={(cartao) => cartao.nome}
      formulario={(props) => <FormCartao {...props} />}
    />
  );
}

type PropsForm = { item?: Cartao; aoConcluir: () => void; aoFechar: () => void };

function FormCartao({ item, aoConcluir, aoFechar }: PropsForm) {
  const [nome, setNome] = useState(item?.nome ?? "");
  const [centavos, setCentavos] = useState(item ? Math.round(item.limite * 100) : 0);
  const [diaFechamento, setDiaFechamento] = useState(item ? String(item.diaFechamento) : "");
  const [diaVencimento, setDiaVencimento] = useState(item ? String(item.diaVencimento) : "");
  const [cor, setCor] = useState(item?.cor ?? COR_PADRAO);

  function salvar() {
    const dados = {
      nome,
      limite: centavos / 100,
      diaFechamento: Number(diaFechamento),
      diaVencimento: Number(diaVencimento),
      cor,
    };
    return item ? cartaoPutById(item.idCartao, dados) : cartaoPost(dados);
  }

  return (
    <FormModal
      titulo={item ? "Editar cartão" : "Cadastrar cartão"}
      subtitulo={item ? "Atualize os dados do cartão." : "Informe o limite e os dias de fechamento e vencimento da fatura."}
      acao={item ? "Salvar" : "Cadastrar"}
      enviar={salvar}
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      <Campo rotulo="Nome" name="nome" autoFocus maxLength={50} value={nome} onChange={(e) => setNome(e.target.value)} />
      <CampoReais rotulo="Limite" nome="limite" centavos={centavos} aoMudar={setCentavos} />
      <CampoDia rotulo="Dia de fechamento" nome="diaFechamento" dia={diaFechamento} aoMudar={setDiaFechamento} />
      <CampoDia rotulo="Dia de vencimento" nome="diaVencimento" dia={diaVencimento} aoMudar={setDiaVencimento} />
      <CampoCor cor={cor} aoMudar={setCor} />
    </FormModal>
  );
}

type PropsDia = { rotulo: string; nome: string; dia: string; aoMudar: (dia: string) => void };

function CampoDia({ rotulo, nome, dia, aoMudar }: PropsDia) {
  return (
    <CampoLista rotulo={rotulo} name={nome} vazio="Selecione" value={dia} onChange={(e) => aoMudar(e.target.value)}>
      {DIAS.map((opcao) => (
        <option key={opcao}>{opcao}</option>
      ))}
    </CampoLista>
  );
}
