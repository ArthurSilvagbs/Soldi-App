"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import { TelaAcesso } from "@/components/acesso";
import { Campo, Enviar, mensagemDeErro } from "@/components/campo";
import { register } from "@/lib/api";

export default function RegisterPage() {
  const router = useRouter();
  const [nome, setNome] = useState("");
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function criarConta(evento: FormEvent) {
    evento.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      await register(nome, email, senha);
      router.push("/login");
    } catch (falha) {
      setErro(mensagemDeErro(falha));
      setEnviando(false);
    }
  }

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
      <form onSubmit={criarConta} className="mt-6 space-y-4">
        <Campo rotulo="Nome" autoComplete="name" maxLength={255} value={nome} onChange={(e) => setNome(e.target.value)} />
        <Campo rotulo="E-mail" type="email" autoComplete="email" maxLength={75} placeholder="voce@exemplo.com" value={email} onChange={(e) => setEmail(e.target.value)} />
        <Campo rotulo="Senha" type="password" autoComplete="new-password" minLength={8} maxLength={72} placeholder="Mínimo de 8 caracteres" value={senha} onChange={(e) => setSenha(e.target.value)} />
        <Enviar enviando={enviando} erro={erro}>
          Criar conta
        </Enviar>
      </form>
    </TelaAcesso>
  );
}
