"use client";

import { useCallback, useState } from "react";
import { Campo, CampoLista, CampoMesAno, CampoReais } from "@/components/campo";
import { ErroComRetentativa } from "@/components/erro-com-retentativa";
import { FormModal } from "@/components/form-modal";
import { Modal } from "@/components/modal";
import { PaginaCadastro } from "@/components/pagina-cadastro";
import type { Coluna } from "@/components/tabela";
import { rendaCltGetById, rendaCltPost, rendaCltPutById, rendaDeleteById, rendaGetAll, rendaPost, rendaPutById } from "@/lib/api";
import { mesAno, reais } from "../formatar";
import type { Renda, RendaCLT } from "../tipos";
import { useDados } from "../use-dados";
import { CamposCLT, ValoresCalculados, valoresIniciais } from "./clt";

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
      formulario={(props) =>
        props.item?.tipo === "CLT" ? <EditarRendaCLT {...props} item={props.item} /> : <FormRenda {...props} />
      }
    />
  );
}

type PropsForm = { item?: Renda; aoConcluir: () => void; aoFechar: () => void };

/** A lista não traz os valores da CLT: busca o detalhe antes de abrir o formulário preenchido. */
function EditarRendaCLT(props: PropsForm & { item: Renda }) {
  const { idRenda } = props.item;
  const buscar = useCallback(() => rendaCltGetById(idRenda), [idRenda]);
  const { dados, erro, recarregar } = useDados(buscar);

  if (dados) return <FormRenda {...props} detalheCLT={dados} />;

  return (
    <Modal titulo="Editar renda" aoFechar={props.aoFechar}>
      {erro ? (
        <ErroComRetentativa mensagem={erro} aoTentar={recarregar} />
      ) : (
        <p className="text-[13px] text-(--apagado)">Carregando...</p>
      )}
    </Modal>
  );
}

/** `detalheCLT` só vem na edição de uma renda CLT. */
function FormRenda({ item, detalheCLT, aoConcluir, aoFechar }: PropsForm & { detalheCLT?: RendaCLT }) {
  // Só se escolhe o tipo no cadastro; na edição ele não muda.
  const [tipo, setTipo] = useState<Renda["tipo"]>(item?.tipo ?? "GENERICA");
  const [valoresCLT, setValoresCLT] = useState(() => valoresIniciais(detalheCLT));
  const [nome, setNome] = useState(item?.nome ?? "");
  const [descricao, setDescricao] = useState(item?.descricao ?? "");
  const [centavos, setCentavos] = useState(item ? Math.round(item.valorLiquido * 100) : 0);
  // A API usa a data completa ("2026-12-01"), sempre no dia 1; aqui o ano e o mês ficam separados.
  const [anoInicial = "", mesInicial = ""] = item?.mesReferencia.split("-") ?? [];
  const [mes, setMes] = useState(mesInicial);
  const [ano, setAno] = useState(anoInicial);

  function salvar() {
    const mesReferencia = `${ano}-${mes}-01`;

    if (tipo === "CLT") {
      // A tela guarda centavos; a API recebe reais.
      const dados = {
        nome,
        descricao,
        mesReferencia,
        salarioBruto: valoresCLT.salarioBruto / 100,
        bonus: valoresCLT.bonus / 100,
        valeRefeicao: valoresCLT.valeRefeicao / 100,
        valeTransporte: valoresCLT.valeTransporte / 100,
        outraAjudaDeCusto: valoresCLT.outraAjudaDeCusto / 100,
        outrosDescontos: valoresCLT.outrosDescontos / 100,
      };
      return item ? rendaCltPutById(item.idRenda, dados) : rendaCltPost(dados);
    }

    const dados = { nome, descricao, valorLiquido: centavos / 100, mesReferencia };
    return item ? rendaPutById(item.idRenda, dados) : rendaPost(dados);
  }

  const subtituloCadastro =
    tipo === "CLT" ? "Informe o salário bruto. Os descontos são calculados ao salvar." : "Informe o valor líquido, já com os descontos.";

  return (
    <FormModal
      titulo={item ? "Editar renda" : "Cadastrar renda"}
      subtitulo={item ? "Altere os dados desta renda." : subtituloCadastro}
      acao={item ? "Salvar" : "Cadastrar"}
      enviar={salvar}
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      {!item && (
        <CampoLista rotulo="Tipo" name="tipo" vazio="Selecione" value={tipo} onChange={(e) => setTipo(e.target.value as Renda["tipo"])}>
          <option value="GENERICA">Genérica</option>
          <option value="CLT">CLT</option>
        </CampoLista>
      )}
      <Campo rotulo="Nome" name="nome" autoFocus maxLength={50} value={nome} onChange={(e) => setNome(e.target.value)} />
      <Campo rotulo="Descrição" name="descricao" maxLength={255} value={descricao} onChange={(e) => setDescricao(e.target.value)} />
      {tipo === "CLT" ? (
        <CamposCLT valores={valoresCLT} aoMudar={setValoresCLT} />
      ) : (
        <CampoReais rotulo="Valor líquido (R$)" nome="valorLiquido" centavos={centavos} aoMudar={setCentavos} />
      )}
      <CampoMesAno rotulo="Mês de referência" nome="mesReferencia" mes={mes} ano={ano} aoMudarMes={setMes} aoMudarAno={setAno} />
      {detalheCLT && <ValoresCalculados renda={detalheCLT} />}
    </FormModal>
  );
}
