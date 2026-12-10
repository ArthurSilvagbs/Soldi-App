"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { TelaAcesso } from "@/components/acesso";
import { Campo, CampoSenha, Enviar } from "@/components/campo";
import { ContextoDeErros, useEnvio } from "@/components/envio";
import { login } from "@/lib/api";

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const { erro, erros, enviando, aoEnviar, limpar } = useEnvio(
    () => login(email, senha),
    () => router.push("/dash"),
  );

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
      <ContextoDeErros.Provider value={{ erros, limpar }}>
        <form onSubmit={aoEnviar} noValidate className="mt-6 space-y-4">
          <Campo rotulo="E-mail" name="email" type="email" autoComplete="email" placeholder="voce@exemplo.com" value={email} onChange={(e) => setEmail(e.target.value)} />
          <CampoSenha rotulo="Senha" name="senha" autoComplete="current-password" value={senha} onChange={(e) => setSenha(e.target.value)} />
          <Enviar enviando={enviando} erro={erro}>
            Entrar
          </Enviar>
        </form>
      </ContextoDeErros.Provider>
    </TelaAcesso>
  );
}
