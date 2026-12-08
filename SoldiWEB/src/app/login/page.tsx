"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import { Campo, Enviar, mensagemDeErro, TelaAcesso } from "@/components/acesso";
import { login } from "@/lib/api";

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function entrar(evento: FormEvent) {
    evento.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      const token = await login(email, senha);
      localStorage.setItem("token", token);
      router.push("/dash");
    } catch (falha) {
      setErro(mensagemDeErro(falha));
      setEnviando(false);
    }
  }

  return (
    <TelaAcesso
      titulo="Entrar"
      subtitulo="Acompanhe sua renda e seus gastos."
      rodape={
        <>
          Não tem conta?{" "}
          <Link href="/register" className="font-semibold text-(--destaque) hover:underline">
            Criar conta
          </Link>
        </>
      }
    >
      <form onSubmit={entrar} className="mt-6 space-y-4">
        <Campo rotulo="E-mail" type="email" autoComplete="email" placeholder="voce@exemplo.com" value={email} onChange={(e) => setEmail(e.target.value)} />
        <Campo rotulo="Senha" type="password" autoComplete="current-password" value={senha} onChange={(e) => setSenha(e.target.value)} />
        <Enviar enviando={enviando} erro={erro}>
          Entrar
        </Enviar>
      </form>
    </TelaAcesso>
  );
}
