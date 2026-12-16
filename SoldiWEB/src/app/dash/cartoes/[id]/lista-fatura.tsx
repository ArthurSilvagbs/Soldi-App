import { Tabela, type Coluna } from "@/components/tabela";
import { CARTAO } from "../../cartoes";
import { dataCompleta, MESES_POR_EXTENSO, reais } from "../../formatar";
import { Icone } from "../../icones";
import type { Fatura, ItemFatura } from "../../tipos";
import { hoje } from "./datas";

const BOTAO_MES = "grid size-9 place-items-center rounded-lg hover:bg-(--suave) disabled:opacity-30";

export function situacaoDaFatura(fatura: Fatura) {
  if (fatura.paga) return "Paga";
  return fatura.dataVencimento < hoje() ? "Em atraso" : "Em aberto";
}

function formaDoItem(item: ItemFatura) {
  if (item.assinatura) return "Assinatura";
  return item.totalParcelas === 1 ? "À vista" : `${item.numeroParcela}/${item.totalParcelas}`;
}

function mesDaFatura(fatura: Fatura) {
  const [ano, mes] = fatura.dataVencimento.split("-").map(Number);
  return `${MESES_POR_EXTENSO[mes - 1]} de ${ano}`;
}

type Props = {
  faturas: Fatura[];
  selecionada?: Fatura;
  idAtual?: string;
  nomes: Map<string, string>;
  aoSelecionar: (idFatura: string) => void;
  aoPagar: (fatura: Fatura) => void;
  aoExcluir: (item: ItemFatura) => void;
};

export function ListaFatura({ faturas, selecionada, idAtual, nomes, aoSelecionar, aoPagar, aoExcluir }: Props) {
  if (!selecionada) {
    return (
      <section className={`${CARTAO} surgir mt-6 p-5`} aria-label="Fatura">
        <h2 className="font-semibold">Fatura</h2>
        <p className="mt-4 text-[13px] text-(--apagado)">Nenhuma compra registrada neste cartão.</p>
      </section>
    );
  }

  const posicao = faturas.indexOf(selecionada);
  const anterior = faturas[posicao - 1];
  const proxima = faturas[posicao + 1];
  const colunas: Coluna<ItemFatura>[] = [
    {
      titulo: "Descrição",
      valor: (item) => (
        <span className="block max-w-sm truncate" title={item.descricao}>
          {item.descricao}
        </span>
      ),
    },
    { titulo: "Pagamento", valor: formaDoItem },
    { titulo: "Categoria", valor: (item) => nomes.get(item.idCategoria) ?? "-" },
    { titulo: "Data da compra", valor: (item) => dataCompleta(item.dataCompra) },
    { titulo: "Valor", valor: (item) => reais(item.valor) },
  ];

  return (
    <section className={`${CARTAO} surgir mt-6 p-5`} aria-label="Fatura">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="font-semibold">{selecionada.idFatura === idAtual ? "Fatura atual" : "Fatura"}</h2>
          <p className="mt-1 text-[13px] text-(--apagado)">
            {situacaoDaFatura(selecionada)} · Vencimento em {dataCompleta(selecionada.dataVencimento)} ·{" "}
            <span className="font-semibold text-(--texto)">{reais(selecionada.total)}</span>
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-3">
          <div className="flex items-center gap-1 text-sm font-medium">
            <button
              type="button"
              aria-label="Fatura anterior"
              disabled={!anterior}
              onClick={() => aoSelecionar(anterior.idFatura)}
              className={BOTAO_MES}
            >
              <Icone nome="anterior" />
            </button>
            <span className="min-w-34 text-center" aria-live="polite">
              {mesDaFatura(selecionada)}
            </span>
            <button
              type="button"
              aria-label="Próxima fatura"
              disabled={!proxima}
              onClick={() => aoSelecionar(proxima.idFatura)}
              className={BOTAO_MES}
            >
              <Icone nome="proxima" />
            </button>
          </div>
          {!selecionada.paga && (
            <button
              type="button"
              onClick={() => aoPagar(selecionada)}
              className="rounded-xl bg-(--suave) px-4 py-2.5 text-sm font-semibold hover:brightness-95"
            >
              Pagar fatura
            </button>
          )}
        </div>
      </div>
      <div className="mt-3">
        <Tabela
          colunas={colunas}
          itens={selecionada.itens}
          chave={(item) => item.idItemFatura}
          acoes={(item) =>
            selecionada.paga ? null : (
              <button
                type="button"
                aria-label={`Excluir ${item.descricao}`}
                title="Excluir compra"
                onClick={() => aoExcluir(item)}
                className="grid size-9 place-items-center rounded-lg text-(--ruim) hover:bg-(--destaque-fundo)"
              >
                <Icone nome="lixeira" />
              </button>
            )
          }
        />
      </div>
    </section>
  );
}
