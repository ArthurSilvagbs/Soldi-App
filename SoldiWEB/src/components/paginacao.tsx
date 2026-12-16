import { Icone } from "@/app/dash/icones";
import { TAMANHOS_DE_PAGINA, type Pagina } from "@/lib/pagina";

const BOTAO =
  "grid size-8 place-items-center rounded-lg hover:bg-(--destaque-fundo) focus-visible:ring-2 focus-visible:ring-(--destaque) focus-visible:outline-none disabled:pointer-events-none disabled:opacity-30";

type Props = {
  pagina: Pagina<unknown>;
  tamanho: number;
  aoMudarPagina: (pagina: number) => void;
  aoMudarTamanho: (tamanho: number) => void;
};

/** Barra discreta abaixo da tabela: itens por página, o trecho que está na tela e as setas de navegação. */
export function Paginacao({ pagina, tamanho, aoMudarPagina, aoMudarTamanho }: Props) {
  const total = Math.max(pagina.totalPaginas, 1);
  const primeiroItem = pagina.itens.length === 0 ? 0 : (pagina.pagina - 1) * tamanho + 1;
  const ultimoItem = primeiroItem === 0 ? 0 : primeiroItem + pagina.itens.length - 1;

  return (
    <nav
      aria-label="Paginação"
      className="mt-2 flex flex-wrap items-center justify-end gap-x-5 gap-y-1 border-t border-(--linha) pt-2 text-[13px] text-(--apagado)"
    >
      <label className="flex items-center gap-2">
        Itens por página
        <span className="relative">
          <select
            value={tamanho}
            onChange={(e) => aoMudarTamanho(Number(e.target.value))}
            className="cursor-pointer appearance-none rounded-md border border-(--linha) bg-transparent py-0.5 pr-6 pl-2 text-[13px] leading-5 font-normal text-(--apagado) outline-none hover:bg-(--suave) focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-(--destaque) *:bg-(--cartao) *:text-(--texto)"
          >
            {TAMANHOS_DE_PAGINA.map((opcao) => (
              <option key={opcao}>{opcao}</option>
            ))}
          </select>
          <span aria-hidden="true" className="pointer-events-none absolute top-1/2 right-1 grid -translate-y-1/2 scale-75 place-items-center">
            <Icone nome="seta" />
          </span>
        </span>
      </label>

      <p className="tabular-nums" aria-live="polite">
        {primeiroItem}–{ultimoItem} de {pagina.totalItens}
      </p>

      <div className="flex">
        <button type="button" aria-label="Primeira página" title="Primeira página" className={BOTAO} disabled={pagina.pagina <= 1} onClick={() => aoMudarPagina(1)}>
          <Icone nome="primeira" />
        </button>
        <button type="button" aria-label="Página anterior" title="Página anterior" className={BOTAO} disabled={pagina.pagina <= 1} onClick={() => aoMudarPagina(pagina.pagina - 1)}>
          <Icone nome="anterior" />
        </button>
        <button type="button" aria-label="Próxima página" title="Próxima página" className={BOTAO} disabled={pagina.pagina >= total} onClick={() => aoMudarPagina(pagina.pagina + 1)}>
          <Icone nome="proxima" />
        </button>
        <button type="button" aria-label="Última página" title="Última página" className={BOTAO} disabled={pagina.pagina >= total} onClick={() => aoMudarPagina(total)}>
          <Icone nome="ultima" />
        </button>
      </div>
    </nav>
  );
}
