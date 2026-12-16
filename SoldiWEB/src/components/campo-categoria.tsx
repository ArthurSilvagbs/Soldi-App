import Link from "next/link";
import { useEffect, useState } from "react";
import type { Categoria } from "@/app/dash/tipos";
import { categoriaGetAll } from "@/lib/api";
import { mensagemDeErro } from "@/lib/erros";
import { CampoLista } from "./campo";
import { ErroComRetentativa } from "./erro-com-retentativa";

export function CampoCategoria({ valor, aoMudar }: { valor: string; aoMudar: (idCategoria: string) => void }) {
  const [categorias, setCategorias] = useState<Categoria[] | null>(null);
  const [erro, setErro] = useState("");

  const carregar = () =>
    categoriaGetAll()
      .then((lista: Categoria[]) => setCategorias(lista.toSorted((a, b) => a.nome.localeCompare(b.nome, "pt-BR"))))
      .catch((falha) => setErro(mensagemDeErro(falha)));

  useEffect(() => {
    carregar();
  }, []);

  return (
    <div className="space-y-4">
      <CampoLista rotulo="Categoria" name="idCategoria" vazio="Selecione" value={valor} onChange={(e) => aoMudar(e.target.value)}>
        {categorias?.map((categoria) => (
          <option key={categoria.idCategoria} value={categoria.idCategoria}>
            {categoria.nome}
          </option>
        ))}
      </CampoLista>
      {erro && (
        <ErroComRetentativa
          mensagem={erro}
          aoTentar={() => {
            setErro("");
            carregar();
          }}
        />
      )}
      {categorias?.length === 0 && (
        <p className="text-[13px] text-(--apagado)">
          Você ainda não tem categorias.{" "}
          <Link href="/dash/categorias" className="font-semibold text-(--destaque-texto) underline">
            Cadastre uma primeiro
          </Link>
          .
        </p>
      )}
    </div>
  );
}
