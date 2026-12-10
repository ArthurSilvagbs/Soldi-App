"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { TelaAcesso } from "@/components/acesso";
import { Campo, CampoSenha, Enviar } from "@/components/campo";
import { ContextoDeErros, useEnvio } from "@/components/envio";
import { register } from "@/lib/api";

export default function RegisterPage() {
  const router = useRouter();
  const [nome, setNome] = useState("");
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const { erro, erros, enviando, aoEnviar, limpar } = useEnvio(
    () => register(nome, email, senha),
    () => router.push("/login"),
  );

  return (
    <TelaAcesso
      titulo="Criar conta"
      subtitulo="Leva menos de um minuto."
      rodape={
        <>
          Já tem conta?{" "}
          <Link href="/login" className="font-semibold text-(--destaque) hover:underline">
            Entrar
          </Link>
        </>
      }
    >
      {/* Os limites são os mesmos do RegisterRequestDTO. */}
      <ContextoDeErros.Provider value={{ erros, limpar }}>
        <form onSubmit={aoEnviar} noValidate className="mt-6 space-y-4">
          <Campo rotulo="Nome" name="nome" autoComplete="name" maxLength={255} value={nome} onChange={(e) => setNome(e.target.value)} />
          <Campo rotulo="E-mail" name="email" type="email" autoComplete="email" maxLength={75} placeholder="voce@exemplo.com" value={email} onChange={(e) => setEmail(e.target.value)} />
          <CampoSenha rotulo="Senha" name="senha" autoComplete="new-password" minLength={8} maxLength={72} placeholder="Mínimo de 8 caracteres" value={senha} onChange={(e) => setSenha(e.target.value)} />
          <Enviar enviando={enviando} erro={erro}>
            Criar conta
          </Enviar>
        </form>
      </ContextoDeErros.Provider>
    </TelaAcesso>
  );
}
