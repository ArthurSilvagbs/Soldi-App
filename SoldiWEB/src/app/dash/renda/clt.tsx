import { CampoReais } from "@/components/campo";
import { reais } from "../formatar";
import type { RendaCLT } from "../tipos";

/** Valores digitados no formulário CLT, em centavos. */
type ValoresCLT = {
  salarioBruto: number;
  bonus: number;
  valeRefeicao: number;
  valeTransporte: number;
  outraAjudaDeCusto: number;
  outrosDescontos: number;
};

const centavos = (valor = 0) => Math.round(valor * 100);

/** Na edição vem do detalhe salvo; no cadastro começa tudo vazio (0). */
export function valoresIniciais(renda?: RendaCLT): ValoresCLT {
  return {
    salarioBruto: centavos(renda?.salarioBruto),
    bonus: centavos(renda?.bonus),
    valeRefeicao: centavos(renda?.valeRefeicao),
    valeTransporte: centavos(renda?.valeTransporte),
    outraAjudaDeCusto: centavos(renda?.outraAjudaDeCusto),
    outrosDescontos: centavos(renda?.outrosDescontos),
  };
}

export function CamposCLT({ valores, aoMudar }: { valores: ValoresCLT; aoMudar: (valores: ValoresCLT) => void }) {
  return (
    <>
      <CampoReais
        rotulo="Salário bruto (R$)"
        nome="salarioBruto"
        centavos={valores.salarioBruto}
        aoMudar={(salarioBruto) => aoMudar({ ...valores, salarioBruto })}
      />
      <CampoReais
        rotulo="Bônus (R$, opcional)"
        nome="bonus"
        opcional
        centavos={valores.bonus}
        aoMudar={(bonus) => aoMudar({ ...valores, bonus })}
      />
      <CampoReais
        rotulo="Vale-refeição (R$, opcional)"
        nome="valeRefeicao"
        opcional
        centavos={valores.valeRefeicao}
        aoMudar={(valeRefeicao) => aoMudar({ ...valores, valeRefeicao })}
      />
      <CampoReais
        rotulo="Vale-transporte (R$, opcional)"
        nome="valeTransporte"
        opcional
        centavos={valores.valeTransporte}
        aoMudar={(valeTransporte) => aoMudar({ ...valores, valeTransporte })}
      />
      <CampoReais
        rotulo="Outra ajuda de custo (R$, opcional)"
        nome="outraAjudaDeCusto"
        opcional
        centavos={valores.outraAjudaDeCusto}
        aoMudar={(outraAjudaDeCusto) => aoMudar({ ...valores, outraAjudaDeCusto })}
      />
      <CampoReais
        rotulo="Outros descontos (R$, opcional)"
        nome="outrosDescontos"
        opcional
        centavos={valores.outrosDescontos}
        aoMudar={(outrosDescontos) => aoMudar({ ...valores, outrosDescontos })}
      />
    </>
  );
}

/** Somente leitura: o que a API calculou da última vez que a renda foi salva. */
export function ValoresCalculados({ renda }: { renda: RendaCLT }) {
  const linhas = [
    { rotulo: "INSS", valor: renda.inss },
    { rotulo: "IRRF", valor: renda.irrf },
    { rotulo: "Desconto de vale-transporte", valor: renda.descontoValeTransporte },
    { rotulo: "Valor líquido", valor: renda.valorLiquido },
  ];

  return (
    <section className="rounded-xl border border-(--linha) p-3.5">
      <h3 className="text-[13px] font-semibold">Calculado no último salvamento</h3>
      <dl className="mt-2 space-y-1 text-sm">
        {linhas.map((linha) => (
          <div key={linha.rotulo} className="flex justify-between gap-3">
            <dt className="text-(--apagado)">{linha.rotulo}</dt>
            <dd className="font-medium">{reais(linha.valor)}</dd>
          </div>
        ))}
      </dl>
    </section>
  );
}
