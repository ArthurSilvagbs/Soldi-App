import { useCallback, useState } from "react";
import { Campo, CampoMesAno, MensagemDeErro } from "@/components/campo";
import { FormModal } from "@/components/form-modal";
import { rendaCltAjustar, rendaCltGetById } from "@/lib/api";
import { reais } from "../formatar";
import type { RendaCLT } from "../tipos";
import { useDados } from "../use-dados";

const doisDecimais = new Intl.NumberFormat("pt-BR", { minimumFractionDigits: 2 });

const paraDigitos = (valor: number | null) => (valor === null ? "" : String(Math.round(valor * 100)));
const paraValor = (digitos: string) => (digitos === "" ? null : Number(digitos) / 100);

type Props = { renda: RendaCLT; aoConcluir: () => void; aoFechar: () => void };

export function AjusteDeVales({ renda, aoConcluir, aoFechar }: Props) {
  const [anoInicial, mesInicial] = renda.mesCalculo.split("-");
  const [mes, setMes] = useState(mesInicial);
  const [ano, setAno] = useState(anoInicial);
  const referencia = `${ano}-${mes}-01`;

  const buscar = useCallback(() => rendaCltGetById(renda.idRenda, referencia), [renda.idRenda, referencia]);
  const { dados, erro } = useDados(buscar);
  const doMes = dados?.mesCalculo === referencia ? dados : undefined;

  const [edicao, setEdicao] = useState<{ mes: string; refeicao: string; transporte: string }>();
  const atual =
    edicao?.mes === referencia
      ? edicao
      : {
          mes: referencia,
          refeicao: paraDigitos(doMes?.ajusteValeRefeicao ?? null),
          transporte: paraDigitos(doMes?.ajusteValeTransporte ?? null),
        };

  function salvar() {
    if (!doMes) return Promise.reject(new Error(erro));
    return rendaCltAjustar(renda.idRenda, referencia, {
      valeRefeicao: paraValor(atual.refeicao),
      valeTransporte: paraValor(atual.transporte),
    });
  }

  return (
    <FormModal
      titulo="Ajustar vales do mês"
      subtitulo="Informe o total do mês. Deixe o campo vazio para usar o cálculo automático."
      acao="Salvar"
      enviar={salvar}
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      <div className="sm:col-span-2">
        <CampoMesAno rotulo="Mês" nome="mes" mes={mes} ano={ano} aoMudarMes={setMes} aoMudarAno={setAno} />
      </div>
      {doMes ? (
        <>
          <CampoTotal
            rotulo="Vale-refeição no mês"
            nome="valeRefeicao"
            digitos={atual.refeicao}
            automatico={doMes.valeRefeicaoAutomatico}
            aoMudar={(refeicao) => setEdicao({ ...atual, refeicao })}
          />
          <CampoTotal
            rotulo="Vale-transporte no mês"
            nome="valeTransporte"
            digitos={atual.transporte}
            automatico={doMes.valeTransporteAutomatico}
            aoMudar={(transporte) => setEdicao({ ...atual, transporte })}
          />
        </>
      ) : (
        <div className="sm:col-span-2">
          {erro ? <MensagemDeErro>{erro}</MensagemDeErro> : <p className="text-[13px] text-(--apagado)">Carregando...</p>}
        </div>
      )}
    </FormModal>
  );
}

type PropsTotal = { rotulo: string; nome: string; digitos: string; automatico: number; aoMudar: (digitos: string) => void };

function CampoTotal({ rotulo, nome, digitos, automatico, aoMudar }: PropsTotal) {
  const texto = digitos === "" ? "" : doisDecimais.format(Number(digitos) / 100);

  function mudar(digitado: string) {
    const novos = digitado.replace(/\D/g, "").slice(0, 13).replace(/^0+(?=\d)/, "");
    const apagandoZero = Number(novos) === 0 && digitado.length < texto.length;
    aoMudar(apagandoZero ? "" : novos);
  }

  return (
    <Campo
      rotulo={rotulo}
      name={nome}
      opcional
      prefixo="R$"
      dica={`Automático: ${reais(automatico)}`}
      inputMode="numeric"
      value={texto}
      onChange={(e) => mudar(e.target.value)}
    />
  );
}
