import { useState } from "react";
import { Campo, CampoLista, CampoReais } from "@/components/campo";
import { CampoCategoria } from "@/components/campo-categoria";
import { FormModal } from "@/components/form-modal";
import { assinaturaPost, compraPost } from "@/lib/api";
import { CampoForma, type Forma } from "./campo-forma";
import { hoje } from "./datas";

const PARCELAS = Array.from({ length: 47 }, (_, i) => i + 2);

const SUBTITULOS: Record<Forma, string> = {
  AVISTA: "O valor é lançado em uma única fatura.",
  PARCELADO: "As parcelas são distribuídas nas próximas faturas.",
  ASSINATURA: "O valor é lançado na fatura todo mês, até o cancelamento.",
};

type Props = { idCartao: string; aoConcluir: () => void; aoFechar: () => void };

export function FormCompra({ idCartao, aoConcluir, aoFechar }: Props) {
  const [forma, setForma] = useState<Forma>("AVISTA");
  const [descricao, setDescricao] = useState("");
  const [idCategoria, setIdCategoria] = useState("");
  const [centavos, setCentavos] = useState(0);
  const [parcelas, setParcelas] = useState("");
  const [data, setData] = useState(hoje);

  const assinatura = forma === "ASSINATURA";

  function salvar() {
    const dados = { idCartao, idCategoria, descricao, valor: centavos / 100 };
    if (assinatura) return assinaturaPost({ ...dados, primeiraCobranca: data });
    return compraPost({ ...dados, parcelas: forma === "PARCELADO" ? Number(parcelas) : 1, dataCompra: data });
  }

  return (
    <FormModal
      titulo="Registrar compra"
      subtitulo={SUBTITULOS[forma]}
      acao="Registrar"
      enviar={salvar}
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      <CampoForma forma={forma} aoMudar={setForma} />
      <div className="sm:col-span-2">
        <Campo rotulo="Descrição" name="descricao" autoFocus maxLength={240} value={descricao} onChange={(e) => setDescricao(e.target.value)} />
      </div>
      <CampoReais rotulo={{ AVISTA: "Valor", PARCELADO: "Valor total", ASSINATURA: "Valor mensal" }[forma]} nome="valor" centavos={centavos} aoMudar={setCentavos} />
      {forma === "PARCELADO" && (
        <CampoLista rotulo="Parcelas" name="parcelas" vazio="Selecione" value={parcelas} onChange={(e) => setParcelas(e.target.value)}>
          {PARCELAS.map((numero) => (
            <option key={numero} value={numero}>
              {numero}x
            </option>
          ))}
        </CampoLista>
      )}
      <CampoCategoria valor={idCategoria} aoMudar={setIdCategoria} />
      <div className={forma === "PARCELADO" ? "" : "sm:col-span-2"}>
        <Campo
          rotulo={assinatura ? "Primeira cobrança" : "Data da compra"}
          name={assinatura ? "primeiraCobranca" : "dataCompra"}
          type="date"
          value={data}
          onChange={(e) => setData(e.target.value)}
        />
      </div>
    </FormModal>
  );
}
