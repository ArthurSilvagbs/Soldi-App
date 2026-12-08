// Em produção, defina NEXT_PUBLIC_API_URL antes do build (veja .env.example).
const URL_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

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
    window.location.replace("/login");
}

/** A API explica a recusa em `message` (ex.: categoria com gastos). Sem isso, usa o texto padrão. */
async function erroDaApi(response: Response, padrao: string) {
    const corpo = await response.json().catch(() => null);
    // Nos erros de validação vem "valorLiquido: O valor...": o nome do campo não interessa a quem usa.
    const mensagem = corpo?.message?.replace(/(^|; )\w+: /g, "$1");
    return new Error(mensagem || padrao);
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
        throw await erroDaApi(response, "Email ou senha inválidos");
    }

    const data = await response.json();
    salvarTokens(data.token, data.refreshToken);
}

export async function register(nome: string, email: string, senha: string) {

    const response = await fetch(`${URL_BASE}/auth/register`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({ nome, email, senha })
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Falha ao criar conta");
    }

    return await response.json();
}

/** Sair: pede à API para invalidar o refreshToken e volta para o login. */
export async function logout() {

    await fetch(`${URL_BASE}/auth/logout`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ refreshToken: localStorage.getItem("refreshToken") })
    }).catch(() => {
        // API fora do ar não pode prender ninguém logado: os tokens saem daqui de qualquer jeito.
    });

    deslogar();
}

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

    // Só desloga se a API recusar o refreshToken; uma falha dela (500) não derruba a sessão.
    if (response.status === 401) {
        deslogar();
        throw new Error("Sessão expirada, faça login novamente.");
    }

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível renovar a sessão");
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
        throw await erroDaApi(response, "Erro ao cadastrar categoria");
    }

    return await response.json();
}

export async function categoriaGetAll() {

    const response = await fetchAutenticado(`${URL_BASE}/categoria`);

    if (response.status === 404) {
        return [];
    }
    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao buscar categorias");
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
        throw await erroDaApi(response, "Erro ao editar categoria");
    }

    return await response.json();
}

export async function categoriaDeleteById(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/categoria/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao excluir categoria");
    }
}

//===== RENDA =====

type DadosRenda = { nome: string; descricao: string; valorLiquido: number; mesReferencia: string };

export async function rendaPost(dados: DadosRenda) {

    const response = await fetchAutenticado(`${URL_BASE}/renda`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao cadastrar renda");
    }

    return await response.json();
}

export async function rendaGetAll() {

    const response = await fetchAutenticado(`${URL_BASE}/renda`);

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao buscar rendas");
    }

    // A API devolve uma página (hoje, as 20 maiores); a lista vem em "content".
    const pagina = await response.json();
    return pagina.content;
}

export async function rendaPutById(id: string, dados: DadosRenda) {

    const response = await fetchAutenticado(`${URL_BASE}/renda/id-renda/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao editar renda");
    }

    return await response.json();
}

export async function rendaDeleteById(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/renda/id-renda/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao excluir renda");
    }
}

//===== GASTO =====

type DadosGasto = { idCategoria: string; descricao: string; valor: number; data: string };

export async function gastoPost(dados: DadosGasto) {

    const response = await fetchAutenticado(`${URL_BASE}/gasto`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao cadastrar gasto");
    }

    return await response.json();
}

export async function gastoGetAll() {

    const response = await fetchAutenticado(`${URL_BASE}/gasto`);

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao buscar gastos");
    }

    // A API devolve uma página (hoje, os 20 mais recentes); a lista vem em "content".
    const pagina = await response.json();
    return pagina.content;
}

export async function gastoPutById(id: string, dados: DadosGasto) {

    const response = await fetchAutenticado(`${URL_BASE}/gasto/id-gasto/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao editar gasto");
    }

    return await response.json();
}

export async function gastoDeleteById(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/gasto/id-gasto/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao excluir gasto");
    }
}

//===== RELATORIO =====

async function buscarRelatorio(caminho: string) {

    const response = await fetchAutenticado(`${URL_BASE}/relatorio/${caminho}`);

    if (!response.ok) {
        throw await erroDaApi(response, "Erro ao buscar o relatório");
    }

    return await response.json();
}

export function relatorioDespesasMesAtual() {
    return buscarRelatorio("despesas-mes-atual");
}

export function relatorioReceitasMesAtual() {
    return buscarRelatorio("receitas-mes-atual");
}

export function relatorioDespesasPorCategoria(mes: number, ano: number) {
    return buscarRelatorio(`despesas-por-categoria?mes=${mes}&ano=${ano}`);
}

export function relatorioDespesasAnualPorCategoria(ano: number) {
    return buscarRelatorio(`despesas-anual-por-categoria?ano=${ano}`);
}

export function relatorioEvolucaoAnual(ano: number) {
    return buscarRelatorio(`evolucao-anual?ano=${ano}`);
}
