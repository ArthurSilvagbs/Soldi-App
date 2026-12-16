"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";
import { logout } from "@/lib/api";
import { Icone } from "./icones";
import { useTema, useTemSessao } from "./navegador";
import "./tema.css";

const TEMAS = [
  { id: "claro", nome: "Tema claro", icone: "sol" },
  { id: "escuro", nome: "Tema escuro", icone: "lua" },
] as const;

const NAV = [
  { href: "/dash", nome: "Dashboard", icone: "dashboard" },
  { href: "/dash/gastos", nome: "Gastos", icone: "recibo" },
  { href: "/dash/cartoes", nome: "Cartões", icone: "cartao" },
  { href: "/dash/categorias", nome: "Categorias", icone: "etiqueta" },
  { href: "/dash/renda", nome: "Renda", icone: "carteira" },
] as const;

const estaNaSecao = (pathname: string, href: string) =>
  pathname === href || (href !== "/dash" && pathname.startsWith(`${href}/`));

export default function DashLayout({ children }: { children: ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const temSessao = useTemSessao();
  const [tema, setTema] = useTema();
  const [lateralAberta, setLateralAberta] = useState(true);

  const nomeNaBarra = `whitespace-nowrap transition-opacity duration-200 ${lateralAberta ? "opacity-100" : "opacity-0"}`;
  const paginaAtual = NAV.find((item) => estaNaSecao(pathname, item.href))?.nome ?? "";

  useEffect(() => {
    if (temSessao === false) router.replace("/login");
  }, [temSessao, router]);

  // Sem sessão, nada do painel chega a aparecer (nem as buscas dele são feitas).
  if (!temSessao) return null;

  return (
    <div data-tema={tema} className="painel flex min-h-dvh flex-1 bg-(--pagina) font-sans text-(--texto)">
      <aside
        className={`sticky top-0 hidden h-dvh shrink-0 flex-col overflow-hidden border-r border-(--linha) bg-(--lateral) p-3 transition-[width] duration-300 ease-out md:flex ${
          lateralAberta ? "w-58" : "w-[4.5625rem]"
        }`}
      >
        {/* Os ícones ficam parados; só a largura muda e os nomes somem. */}
        <p className="flex items-center gap-2 py-3 pl-2.5 text-lg font-semibold">
          <span className="grid size-7 shrink-0 place-items-center rounded-lg bg-(--destaque) text-sm text-white">S</span>
          <span className={nomeNaBarra}>Soldi</span>
        </p>
        <nav aria-label="Principal" className="mt-3 flex flex-col gap-1">
          {NAV.map(({ href, nome, icone }) => (
            <Link
              key={href}
              href={href}
              aria-current={estaNaSecao(pathname, href) ? "page" : undefined}
              title={lateralAberta ? undefined : nome}
              className={`flex h-12 items-center gap-3 rounded-xl pl-[0.97rem] text-sm font-medium ${
                estaNaSecao(pathname, href) ? "bg-(--destaque-fundo) text-(--destaque-texto)" : "text-(--apagado) hover:bg-(--suave)"
              }`}
            >
              <span className="shrink-0">
                <Icone nome={icone} />
              </span>
              <span className={nomeNaBarra}>{nome}</span>
            </Link>
          ))}
        </nav>
        <button
          type="button"
          onClick={logout}
          title={lateralAberta ? undefined : "Sair"}
          className="mt-auto mb-2 flex h-12 shrink-0 items-center gap-3 rounded-xl pl-[0.97rem] text-sm font-medium text-(--apagado) hover:bg-(--suave) hover:text-(--ruim)"
        >
          <span className="shrink-0">
            <Icone nome="sair" />
          </span>
          <span className={nomeNaBarra}>Sair</span>
        </button>
        <div className="relative h-[4.25rem] w-12 shrink-0">
          <span
            aria-hidden="true"
            className={`absolute inset-y-0 left-1.5 w-9 rounded-full bg-(--suave) transition-opacity duration-300 ${
              lateralAberta ? "opacity-0" : "opacity-100"
            }`}
          />
          {TEMAS.map(({ id, nome, icone }, i) => (
            <button
              key={id}
              type="button"
              aria-label={nome}
              aria-pressed={tema === id}
              onClick={() => setTema(id)}
              style={{ transform: lateralAberta ? `translate(${4 + i * 36}px, 36px)` : `translate(8px, ${2 + i * 32}px)` }}
              className={`absolute top-0 left-0 grid size-8 place-items-center rounded-full transition-[transform,background-color,color] duration-300 ease-out ${
                tema === id ? "bg-(--destaque-fundo) text-(--destaque-texto)" : "text-(--apagado)"
              }`}
            >
              <Icone nome={icone} />
            </button>
          ))}
        </div>
      </aside>

      <div className="min-w-0 flex-1">
        <div className="flex items-center gap-4 px-5 py-4 text-[13px]">
          <button
            type="button"
            aria-label="Recolher ou expandir a barra lateral"
            aria-expanded={lateralAberta}
            onClick={() => setLateralAberta(!lateralAberta)}
            className="hidden text-(--apagado) md:block"
          >
            <Icone nome="painel" />
          </button>
          <p className="text-(--apagado)">
            Soldi / <span className="font-semibold text-(--texto)">{paginaAtual}</span>
          </p>
          {/* No celular não há barra lateral: tema e sair ficam aqui em cima. */}
          <div className="ml-auto flex gap-1 md:hidden">
            <button
              type="button"
              aria-label={tema === "claro" ? "Tema escuro" : "Tema claro"}
              onClick={() => setTema(tema === "claro" ? "escuro" : "claro")}
              className="grid size-10 place-items-center rounded-xl text-(--apagado)"
            >
              <Icone nome={tema === "claro" ? "lua" : "sol"} />
            </button>
            <button type="button" aria-label="Sair" onClick={logout} className="grid size-10 place-items-center rounded-xl text-(--apagado)">
              <Icone nome="sair" />
            </button>
          </div>
        </div>

        {/* No celular, o respiro de baixo impede que o menu cubra o fim da página. */}
        <main className="mx-auto max-w-[1450px] px-5 pt-3 pb-28 md:pb-10">{children}</main>
      </div>

      <nav
        aria-label="Principal"
        className="fixed inset-x-0 bottom-0 z-10 grid grid-cols-5 border-t border-(--linha) bg-(--lateral) px-2 pt-1.5 pb-[max(0.375rem,env(safe-area-inset-bottom))] md:hidden"
      >
        {NAV.map(({ href, nome, icone }) => (
          <Link
            key={href}
            href={href}
            aria-current={estaNaSecao(pathname, href) ? "page" : undefined}
            className={`flex flex-col items-center gap-1 rounded-xl py-2 text-[11px] font-medium ${
              estaNaSecao(pathname, href) ? "bg-(--destaque-fundo) text-(--destaque-texto)" : "text-(--apagado)"
            }`}
          >
            <Icone nome={icone} />
            {nome}
          </Link>
        ))}
      </nav>
    </div>
  );
}
