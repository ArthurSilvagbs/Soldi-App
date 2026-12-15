import { CampoReais } from "@/components/campo";
import { mesAno, reais } from "../formatar";
import type { RendaCLT } from "../tipos";

/** Valores digitados no formulário CLT, em centavos. */
type ValoresCLT = {
  salarioBruto: number;
  bonus: number;
  valeRefeicaoDia: number;
  valeTransporteDia: number;
  outraAjudaDeCusto: number;
  outrosDescontos: number;
};

const centavos = (valor = 0) => Math.round(valor * 100);

/** Na edição vem do detalhe salvo; no cadastro começa tudo vazio (0). */
export function valoresIniciais(renda?: RendaCLT): ValoresCLT {
  return {
    salarioBruto: centavos(renda?.salarioBruto),
    bonus: centavos(renda?.bonus),
    valeRefeicaoDia: centavos(renda?.valeRefeicaoDia),
    valeTransporteDia: centavos(renda?.valeTransporteDia),
    outraAjudaDeCusto: centavos(renda?.outraAjudaDeCusto),
    outrosDescontos: centavos(renda?.outrosDescontos),
  };
}

export function CamposCLT({ valores, aoMudar }: { valores: ValoresCLT; aoMudar: (valores: ValoresCLT) => void }) {
  return (
    <>
      <CampoReais
        rotulo="Bônus"
        dica="Opcional · valor mensal"
        nome="bonus"
        opcional
        centavos={valores.bonus}
        aoMudar={(bonus) => aoMudar({ ...valores, bonus })}
      />
      <CampoReais
        rotulo="Vale-refeição"
        dica="Opcional · valor por dia útil"
        nome="valeRefeicaoDia"
        opcional
        centavos={valores.valeRefeicaoDia}
        aoMudar={(valeRefeicaoDia) => aoMudar({ ...valores, valeRefeicaoDia })}
      />
      <CampoReais
        rotulo="Vale-transporte"
        dica="Opcional · valor por dia útil"
        nome="valeTransporteDia"
        opcional
        centavos={valores.valeTransporteDia}
        aoMudar={(valeTransporteDia) => aoMudar({ ...valores, valeTransporteDia })}
      />
      <CampoReais
        rotulo="Ajuda de custo"
        dica="Opcional · valor mensal"
        nome="outraAjudaDeCusto"
        opcional
        centavos={valores.outraAjudaDeCusto}
        aoMudar={(outraAjudaDeCusto) => aoMudar({ ...valores, outraAjudaDeCusto })}
      />
      <CampoReais
        rotulo="Outros descontos"
        dica="Opcional · valor mensal"
        nome="outrosDescontos"
        opcional
        centavos={valores.outrosDescontos}
        aoMudar={(outrosDescontos) => aoMudar({ ...valores, outrosDescontos })}
      />
    </>
  );
}

export function ValoresCalculados({ renda, aoAjustar }: { renda: RendaCLT; aoAjustar: () => void }) {
  const linhas = [
    { rotulo: renda.ajusteValeRefeicao === null ? "Vale-refeição" : "Vale-refeição (ajustado)", valor: renda.valeRefeicaoNoMes },
    { rotulo: renda.ajusteValeTransporte === null ? "Vale-transporte" : "Vale-transporte (ajustado)", valor: renda.valeTransporteNoMes },
    { rotulo: "INSS", valor: renda.inss },
    { rotulo: "IRRF", valor: renda.irrf },
    { rotulo: "Desconto de vale-transporte", valor: renda.descontoValeTransporte },
    { rotulo: "Valor líquido", valor: renda.valorLiquido },
  ];

  return (
    <section className="rounded-xl border border-(--linha) p-3.5">
      <div className="flex items-center justify-between gap-3">
        <h3 className="text-[13px] font-semibold">
          {mesAno(renda.mesCalculo)} · {renda.diasUteis} dias úteis
        </h3>
        <button type="button" onClick={aoAjustar} className="text-[13px] font-semibold text-(--destaque) hover:underline">
          Ajustar vales do mês
        </button>
      </div>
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
