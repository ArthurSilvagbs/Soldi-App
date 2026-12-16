"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useCallback, useState } from "react";
import { Aviso } from "@/components/aviso";
import { CartaoVisual } from "@/components/cartao-visual";
import { ErroComRetentativa } from "@/components/erro-com-retentativa";
import { FormModal } from "@/components/form-modal";
import {
  assinaturaDeleteById,
  assinaturaGetByCartao,
  cartaoGetById,
  categoriaGetAll,
  compraDeleteById,
  faturaGetByCartao,
  faturaPagar,
} from "@/lib/api";
import { CARTAO } from "../../cartoes";
import { dataCompleta, reais } from "../../formatar";
import { Icone } from "../../icones";
import type { Assinatura, Cartao, Categoria, Fatura, ItemFatura } from "../../tipos";
import { useDados } from "../../use-dados";
import { melhorDiaParaCompra } from "./datas";
import { FormCompra } from "./form-compra";
import { ListaAssinaturas } from "./lista-assinaturas";
import { ListaFatura, situacaoDaFatura } from "./lista-fatura";

export default function DetalheCartaoPage() {
  const { id } = useParams<{ id: string }>();
  const buscar = useCallback(async () => {
    const [cartao, faturas, assinaturas, categorias]: [Cartao, Fatura[], Assinatura[], Categoria[]] = await Promise.all([
      cartaoGetById(id),
      faturaGetByCartao(id),
      assinaturaGetByCartao(id),
      categoriaGetAll(),
    ]);
    const nomes = new Map(categorias.map((categoria) => [categoria.idCategoria, categoria.nome]));
    return { cartao, faturas, assinaturas, nomes };
  }, [id]);
  const { dados, erro, recarregar, atualizar } = useDados(buscar);

  const [idSelecionada, setIdSelecionada] = useState<string | null>(null);
  const [comprando, setComprando] = useState(false);
  const [emPagamento, setEmPagamento] = useState<Fatura | null>(null);
  const [emExclusao, setEmExclusao] = useState<ItemFatura | null>(null);
  const [emCancelamento, setEmCancelamento] = useState<Assinatura | null>(null);
  const [aviso, setAviso] = useState<{ texto: string } | null>(null);
  const esconderAviso = useCallback(() => setAviso(null), []);

  const concluir = (texto: string) => () => {
    setAviso({ texto });
    atualizar();
  };

  if (erro) return <ErroComRetentativa mensagem={erro} aoTentar={recarregar} />;
  if (!dados) return <p className="text-[13px] text-(--apagado)">Carregando...</p>;

  const { cartao, faturas, assinaturas, nomes } = dados;
  const emAberto = faturas.filter((fatura) => !fatura.paga);
  const atual = emAberto[0];
  const disponivel = cartao.limite - emAberto.reduce((soma, fatura) => soma + fatura.total, 0);
  const selecionada = faturas.find((fatura) => fatura.idFatura === idSelecionada) ?? atual ?? faturas.at(-1);

  return (
    <>
      <header className="surgir flex flex-wrap items-end justify-between gap-3">
        <div className="min-w-0">
          <Link href="/dash/cartoes" className="inline-flex items-center gap-1 text-[13px] font-medium text-(--apagado) hover:text-(--texto)">
            <Icone nome="anterior" />
            Cartões
          </Link>
          <h1 className="mt-1 truncate text-3xl font-semibold tracking-tight">{cartao.nome}</h1>
        </div>
        <button
          type="button"
          onClick={() => setComprando(true)}
          className="rounded-xl bg-(--destaque) px-4 py-2.5 text-sm font-semibold text-white hover:brightness-110"
        >
          Nova compra
        </button>
      </header>

      <div className="mt-6 grid items-center gap-6 lg:grid-cols-[22.5rem_minmax(0,1fr)]">
        <div className="flex justify-center">
          <CartaoVisual nome={cartao.nome} cor={cartao.cor} />
        </div>
        <dl className="grid h-full gap-4 sm:grid-cols-2">
          <Dado
            rotulo="Fatura atual"
            valor={reais(atual?.total ?? 0)}
            legenda={atual ? situacaoDaFatura(atual) : "Nenhuma fatura em aberto"}
          />
          <Dado rotulo="Limite disponível" valor={reais(disponivel)} legenda={`de ${reais(cartao.limite)}`} />
          <Dado
            rotulo="Vencimento"
            valor={atual ? dataCompleta(atual.dataVencimento) : `Dia ${cartao.diaVencimento}`}
            legenda={`Todo dia ${cartao.diaVencimento}`}
          />
          <Dado
            rotulo="Melhor dia para compra"
            valor={dataCompleta(melhorDiaParaCompra(cartao.diaFechamento))}
            legenda={`Fechamento todo dia ${cartao.diaFechamento}`}
          />
        </dl>
      </div>

      <ListaFatura
        faturas={faturas}
        selecionada={selecionada}
        idAtual={atual?.idFatura}
        nomes={nomes}
        aoSelecionar={setIdSelecionada}
        aoPagar={setEmPagamento}
        aoExcluir={setEmExclusao}
      />

      <ListaAssinaturas assinaturas={assinaturas} nomes={nomes} aoCancelar={setEmCancelamento} />

      {comprando && (
        <FormCompra idCartao={cartao.idCartao} aoConcluir={concluir("Compra registrada")} aoFechar={() => setComprando(false)} />
      )}

      {emPagamento && (
        <FormModal
          titulo="Pagar fatura"
          acao="Confirmar pagamento"
          estreito
          enviar={() => faturaPagar(emPagamento.idFatura)}
          aoConcluir={() => {
            setIdSelecionada(emPagamento.idFatura);
            concluir("Pagamento registrado")();
          }}
          aoFechar={() => setEmPagamento(null)}
        >
          <p className="text-sm sm:col-span-2">
            Registrar o pagamento de <strong>{reais(emPagamento.total)}</strong>, com vencimento em{" "}
            {dataCompleta(emPagamento.dataVencimento)}? Os itens serão lançados como gastos na data de hoje.
          </p>
        </FormModal>
      )}

      {emExclusao && (
        <FormModal
          titulo="Excluir compra"
          acao="Excluir"
          perigo
          enviar={() => compraDeleteById(emExclusao.idCompra)}
          aoConcluir={concluir("Compra excluída")}
          aoFechar={() => setEmExclusao(null)}
        >
          <p className="text-sm break-words sm:col-span-2">
            Excluir <strong>{emExclusao.descricao}</strong>?
            {emExclusao.totalParcelas > 1 && ` As ${emExclusao.totalParcelas} parcelas serão removidas.`}
            {emExclusao.assinatura && " Somente esta cobrança será removida."} Esta ação não pode ser desfeita.
          </p>
        </FormModal>
      )}

      {emCancelamento && (
        <FormModal
          titulo="Cancelar assinatura"
          acao="Cancelar assinatura"
          voltar="Voltar"
          perigo
          enviar={() => assinaturaDeleteById(emCancelamento.idAssinatura)}
          aoConcluir={concluir("Assinatura cancelada")}
          aoFechar={() => setEmCancelamento(null)}
        >
          <p className="text-sm break-words sm:col-span-2">
            Cancelar <strong>{emCancelamento.descricao}</strong>? As próximas cobranças não serão lançadas. As já lançadas permanecem
            nas faturas.
          </p>
        </FormModal>
      )}

      <Aviso aviso={aviso} aoSumir={esconderAviso} />
    </>
  );
}

function Dado({ rotulo, valor, legenda }: { rotulo: string; valor: string; legenda: string }) {
  return (
    <div className={`${CARTAO} surgir flex flex-col justify-center p-5`}>
      <dt className="text-sm text-(--apagado)">{rotulo}</dt>
      <dd className="mt-1.5 text-2xl font-semibold tracking-tight">{valor}</dd>
      <dd className="mt-1 text-xs text-(--apagado)">{legenda}</dd>
    </div>
  );
}
