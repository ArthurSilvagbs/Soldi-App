const URL_BASE = "http://localhost:8080";

function salvarTokens(token: string, refreshToken: string) {
    localStorage.setItem("token", token);
    localStorage.setItem("refreshToken", refreshToken);
}

function limparTokens() {
    localStorage.removeItem("token");
    localStorage.removeItem("refreshToken");
}

/** Sessão acabou (token e refresh token expirados): limpa tudo e manda pro login. */
function deslogar() {
    limparTokens();
    window.location.href = "/login";
}

//===== AUTH =====

export async function login(email: string, senha: string) {

    const response = await fetch(`${URL_BASE}/auth/login`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ email, senha })
    });

    if (!response.ok) {
        throw new Error("Email ou senha inválidos");
    }

    const data = await response.json();
    salvarTokens(data.token, data.refreshToken);

    return data.token;
}

export async function register(nome: string, email: string, senha: string) {

    const response = await fetch(`${URL_BASE}/auth/register`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({ nome, email, senha })
    });

    if (!response.ok) {
        throw new Error("Falha ao criar conta");
    }

    return await response.json();
}

//===== AUTH =====


//===== CATEGORIA =====

/** O SecurityFilter da API só autentica a request se este header vier nela. */
function cabecalhoAuth() {
    return { Authorization: `Bearer ${localStorage.getItem("token")}` };
}

/**
 * Troca o refreshToken por um par novo de tokens, quando o token de acesso expira.
 * O refreshToken só serve uma vez (a API rotaciona e recusa reuso), então duas
 * renovações ao mesmo tempo não podem acontecer: a segunda só espera a primeira.
 */
let renovacaoEmAndamento: Promise<void> | null = null;

function renovarToken() {
    if (!renovacaoEmAndamento) {
        renovacaoEmAndamento = renovar().finally(() => {
            renovacaoEmAndamento = null;
        });
    }

    return renovacaoEmAndamento;
}

async function renovar() {
    const refreshToken = localStorage.getItem("refreshToken");

    if (!refreshToken) {
        deslogar();
        throw new Error("Sessão expirada, faça login novamente.");
    }

    const response = await fetch(`${URL_BASE}/auth/refresh`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ refreshToken })
    });

    if (!response.ok) {
        deslogar();
        throw new Error("Sessão expirada, faça login novamente.");
    }

    const data = await response.json();
    salvarTokens(data.token, data.refreshToken);
}

/** Fetch autenticado: se o token tiver expirado (401), renova sozinho e tenta de novo uma vez. */
async function fetchAutenticado(url: string, opcoes: RequestInit = {}) {
    const resposta = await fetch(url, { ...opcoes, headers: { ...opcoes.headers, ...cabecalhoAuth() } });

    if (resposta.status !== 401) {
        return resposta;
    }

    await renovarToken();

    return fetch(url, { ...opcoes, headers: { ...opcoes.headers, ...cabecalhoAuth() } });
}

export async function categoriaPost(nome: string) {

    const response = await fetchAutenticado(`${URL_BASE}/categoria`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ nome })
    });

    if (!response.ok) {
        throw new Error("Erro ao cadastrar categoria")
    }

    return await response.json();
}

export async function categoriaGetByNome(nome: string) {

    const response = await fetchAutenticado(`${URL_BASE}/categoria/${nome}`);

    if (!response.ok) {
        throw new Error("Erro ao buscar categoria")
    }

    return await response.json();
}

export async function categoriaGetAll() {

    const response = await fetchAutenticado(`${URL_BASE}/categoria`);

    if (response.status === 404) {
        return [];
    }
    if (!response.ok) {
        throw new Error("Erro ao buscar categorias");
    }

    return await response.json();
}

export async function categoriaPutById(id: string, nome: string) {

    const response = await fetchAutenticado(`${URL_BASE}/categoria/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ nome })
    });

    if (!response.ok) {
        throw new Error("Erro ao editar categoria")
    }

    return await response.json();
}

export async function categoriaDeleteById(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/categoria/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw new Error("Erro ao excluir categoria")
    }
}
