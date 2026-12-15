"use client";

import { useCallback, useState } from "react";
import { Campo, CampoLista, CampoMesAno, CampoReais } from "@/components/campo";
import { ErroComRetentativa } from "@/components/erro-com-retentativa";
import { FormModal } from "@/components/form-modal";
import { Modal } from "@/components/modal";
import { PaginaCadastro } from "@/components/pagina-cadastro";
import { SecaoDoForm } from "@/components/secao-do-form";
import type { Coluna } from "@/components/tabela";
import { rendaCltGetById, rendaCltPost, rendaCltPutById, rendaDeleteById, rendaGetAll, rendaPost, rendaPutById } from "@/lib/api";
import { mesAno, reais } from "../formatar";
import type { Renda, RendaCLT } from "../tipos";
import { useDados } from "../use-dados";
import { AjusteDeVales } from "./ajuste";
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
  { titulo: "Período", valor: (renda) => periodo(renda) },
];

type Repeticao = "UNICA" | "ATE" | "SEMPRE";
type Escopo = "TUDO" | "PARTIR";

function repeticaoDe(renda: Renda): Repeticao {
  if (renda.mesFim === null) return "SEMPRE";
  return renda.mesFim === renda.mesReferencia ? "UNICA" : "ATE";
}

function periodo(renda: Renda) {
  const inicio = mesAno(renda.mesReferencia);
  if (renda.mesFim === null) return `Desde ${inicio}`;
  return renda.mesFim === renda.mesReferencia ? inicio : `${inicio} – ${mesAno(renda.mesFim)}`;
}

export default function RendaPage() {
  return (
    <PaginaCadastro<Renda>
      titulo="Renda"
      descricao="Gerencie suas receitas pontuais e recorrentes."
      tituloLista="Suas rendas"
      textoNovo="Nova renda"
      textoVazio="Nenhuma renda cadastrada."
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
  const [repeticao, setRepeticao] = useState<Repeticao | "">(item ? repeticaoDe(item) : "");
  const [anoFimInicial = "", mesFimInicial = ""] = item?.mesFim?.split("-") ?? [];
  const [mesFinal, setMesFinal] = useState(mesFimInicial);
  const [anoFinal, setAnoFinal] = useState(anoFimInicial);

  const [ajustando, setAjustando] = useState(false);

  const recorrente = item !== undefined && repeticaoDe(item) !== "UNICA";
  const [escopo, setEscopo] = useState<Escopo | "">("");
  const [mesVigencia, setMesVigencia] = useState("");
  const [anoVigencia, setAnoVigencia] = useState("");
  const aPartirDeUmMes = recorrente && escopo === "PARTIR";

  function salvar() {
    const vigencia = `${anoVigencia}-${mesVigencia}-01`;
    const inicio = aPartirDeUmMes ? vigencia : `${ano}-${mes}-01`;
    const mesFim = repeticao === "SEMPRE" ? null : repeticao === "UNICA" ? inicio : `${anoFinal}-${mesFinal}-01`;
    const datas = {
      mesReferencia: aPartirDeUmMes ? (item?.mesReferencia ?? inicio) : inicio,
      mesFim,
      aplicarAPartirDe: aPartirDeUmMes ? vigencia : undefined,
    };

    if (tipo === "CLT") {
      // A tela guarda centavos; a API recebe reais.
      const dados = {
        nome,
        descricao,
        ...datas,
        salarioBruto: valoresCLT.salarioBruto / 100,
        bonus: valoresCLT.bonus / 100,
        valeRefeicaoDia: valoresCLT.valeRefeicaoDia / 100,
        valeTransporteDia: valoresCLT.valeTransporteDia / 100,
        outraAjudaDeCusto: valoresCLT.outraAjudaDeCusto / 100,
        outrosDescontos: valoresCLT.outrosDescontos / 100,
      };
      return item ? rendaCltPutById(item.idRenda, dados) : rendaCltPost(dados);
    }

    const dados = { nome, descricao, valorLiquido: centavos / 100, ...datas };
    return item ? rendaPutById(item.idRenda, dados) : rendaPost(dados);
  }

  const subtituloCadastro =
    tipo === "CLT" ? "Informe o salário bruto. Os descontos são calculados automaticamente." : "Informe o valor líquido recebido.";

  if (ajustando && detalheCLT) return <AjusteDeVales renda={detalheCLT} aoConcluir={aoConcluir} aoFechar={aoFechar} />;

  return (
    <FormModal
      titulo={item ? "Editar renda" : "Cadastrar renda"}
      subtitulo={item ? "Atualize os dados da renda." : subtituloCadastro}
      acao={item ? "Salvar" : "Cadastrar"}
      enviar={salvar}
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      {!item && (
        <div className="sm:col-span-2">
          <CampoLista rotulo="Tipo" name="tipo" vazio="Selecione" value={tipo} onChange={(e) => setTipo(e.target.value as Renda["tipo"])}>
            <option value="GENERICA">Genérica</option>
            <option value="CLT">CLT</option>
          </CampoLista>
        </div>
      )}
      {tipo === "CLT" && <SecaoDoForm titulo="Dados da renda" />}
      <Campo rotulo="Nome" name="nome" autoFocus maxLength={50} value={nome} onChange={(e) => setNome(e.target.value)} />
      {tipo === "CLT" ? (
        <CampoReais
          rotulo="Salário bruto"
          nome="salarioBruto"
          centavos={valoresCLT.salarioBruto}
          aoMudar={(salarioBruto) => setValoresCLT({ ...valoresCLT, salarioBruto })}
        />
      ) : (
        <CampoReais rotulo="Valor líquido" nome="valorLiquido" centavos={centavos} aoMudar={setCentavos} />
      )}
      <div className="sm:col-span-2">
        <Campo rotulo="Descrição" name="descricao" maxLength={255} value={descricao} onChange={(e) => setDescricao(e.target.value)} />
      </div>
      {tipo === "CLT" && (
        <>
          <SecaoDoForm titulo="Benefícios e descontos" />
          <CamposCLT valores={valoresCLT} aoMudar={setValoresCLT} />
          <SecaoDoForm titulo="Período" />
        </>
      )}
      {recorrente && (
        <div className="sm:col-span-2">
          <CampoLista rotulo="Alteração" name="escopo" vazio="Selecione" value={escopo} onChange={(e) => setEscopo(e.target.value as Escopo)}>
            <option value="TUDO">Corrigir todo o período</option>
            <option value="PARTIR">Aplicar a partir de um mês</option>
          </CampoLista>
          {aPartirDeUmMes && (
            <p className="mt-1.5 text-[12px] text-(--apagado)">
              Os meses anteriores à vigência continuam com os valores atuais. A renda passa a ter um novo registro a partir do mês escolhido.
            </p>
          )}
        </div>
      )}
      <CampoLista rotulo="Recorrência" name="repeticao" vazio="Selecione" value={repeticao} onChange={(e) => setRepeticao(e.target.value as Repeticao)}>
        <option value="UNICA">Única</option>
        <option value="ATE">Mensal, por prazo determinado</option>
        <option value="SEMPRE">Mensal, por prazo indeterminado</option>
      </CampoLista>
      {aPartirDeUmMes ? (
        <CampoMesAno
          rotulo="Vigência a partir de"
          nome="aplicarAPartirDe"
          mes={mesVigencia}
          ano={anoVigencia}
          aoMudarMes={setMesVigencia}
          aoMudarAno={setAnoVigencia}
          anosParaFrente={5}
        />
      ) : (
        <CampoMesAno
          rotulo={repeticao === "ATE" || repeticao === "SEMPRE" ? "Início" : "Mês de referência"}
          nome="mesReferencia"
          mes={mes}
          ano={ano}
          aoMudarMes={setMes}
          aoMudarAno={setAno}
        />
      )}
      {repeticao === "ATE" && (
        <CampoMesAno
          rotulo="Término"
          nome="mesFim"
          mes={mesFinal}
          ano={anoFinal}
          aoMudarMes={setMesFinal}
          aoMudarAno={setAnoFinal}
          anosParaFrente={5}
        />
      )}
      {detalheCLT && (
        <div className="sm:col-span-2">
          <ValoresCalculados renda={detalheCLT} aoAjustar={() => setAjustando(true)} />
        </div>
      )}
      {tipo === "CLT" && (
        <p className="text-[12px] text-(--apagado) sm:col-span-2">
          O valor líquido é uma estimativa. INSS, IRRF e desconto de vale-transporte são calculados automaticamente; em &quot;Outros descontos&quot;,
          informe apenas os demais (plano de saúde, empréstimo consignado, adiantamento salarial, faltas e atrasos). O IRRF não considera dependentes nem pensão alimentícia.
        </p>
      )}
    </FormModal>
  );
}
