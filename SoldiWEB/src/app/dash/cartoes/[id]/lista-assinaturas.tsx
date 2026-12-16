import { Tabela, type Coluna } from "@/components/tabela";
import { CARTAO } from "../../cartoes";
import { dataCompleta, reais } from "../../formatar";
import { Icone } from "../../icones";
import type { Assinatura } from "../../tipos";

type Props = { assinaturas: Assinatura[]; nomes: Map<string, string>; aoCancelar: (assinatura: Assinatura) => void };

export function ListaAssinaturas({ assinaturas, nomes, aoCancelar }: Props) {
  if (assinaturas.length === 0) return null;

  const colunas: Coluna<Assinatura>[] = [
    {
      titulo: "Descrição",
      valor: (assinatura) => (
        <span className="block max-w-sm truncate" title={assinatura.descricao}>
          {assinatura.descricao}
        </span>
      ),
    },
    { titulo: "Categoria", valor: (assinatura) => nomes.get(assinatura.idCategoria) ?? "-" },
    { titulo: "Próxima cobrança", valor: (assinatura) => dataCompleta(assinatura.proximaCobranca) },
    { titulo: "Valor mensal", valor: (assinatura) => reais(assinatura.valor) },
  ];

  return (
    <section className={`${CARTAO} surgir mt-6 p-5`} aria-label="Assinaturas">
      <h2 className="font-semibold">Assinaturas</h2>
      <div className="mt-3">
        <Tabela
          colunas={colunas}
          itens={assinaturas}
          chave={(assinatura) => assinatura.idAssinatura}
          acoes={(assinatura) => (
            <button
              type="button"
              aria-label={`Cancelar ${assinatura.descricao}`}
              title="Cancelar assinatura"
              onClick={() => aoCancelar(assinatura)}
              className="grid size-9 place-items-center rounded-lg text-(--ruim) hover:bg-(--destaque-fundo)"
            >
              <Icone nome="lixeira" />
            </button>
          )}
        />
      </div>
    </section>
  );
}
