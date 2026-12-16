import { useState } from "react";
import { Campo, CampoLista, CampoReais } from "@/components/campo";
import { CampoCategoria } from "@/components/campo-categoria";
import { FormModal } from "@/components/form-modal";
import { compraPost } from "@/lib/api";
import { hoje } from "./datas";

const PARCELAS = Array.from({ length: 48 }, (_, i) => i + 1);

type Props = { idCartao: string; aoConcluir: () => void; aoFechar: () => void };

export function FormCompra({ idCartao, aoConcluir, aoFechar }: Props) {
  const [descricao, setDescricao] = useState("");
  const [idCategoria, setIdCategoria] = useState("");
  const [centavos, setCentavos] = useState(0);
  const [parcelas, setParcelas] = useState("1");
  const [dataCompra, setDataCompra] = useState(hoje);

  return (
    <FormModal
      titulo="Registrar compra"
      subtitulo="Compras parceladas são distribuídas nas próximas faturas."
      acao="Registrar"
      enviar={() =>
        compraPost({ idCartao, idCategoria, descricao, valor: centavos / 100, parcelas: Number(parcelas), dataCompra })
      }
      aoConcluir={aoConcluir}
      aoFechar={aoFechar}
    >
      <div className="sm:col-span-2">
        <Campo rotulo="Descrição" name="descricao" autoFocus maxLength={240} value={descricao} onChange={(e) => setDescricao(e.target.value)} />
      </div>
      <CampoReais rotulo="Valor total" nome="valor" centavos={centavos} aoMudar={setCentavos} />
      <CampoLista rotulo="Parcelas" name="parcelas" vazio="Selecione" value={parcelas} onChange={(e) => setParcelas(e.target.value)}>
        {PARCELAS.map((numero) => (
          <option key={numero} value={numero}>
            {numero === 1 ? "À vista" : `${numero}x`}
          </option>
        ))}
      </CampoLista>
      <CampoCategoria valor={idCategoria} aoMudar={setIdCategoria} />
      <Campo rotulo="Data da compra" name="dataCompra" type="date" value={dataCompra} onChange={(e) => setDataCompra(e.target.value)} />
    </FormModal>
  );
}
