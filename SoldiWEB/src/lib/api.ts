import type { Assinatura, Cartao, Fatura, Gasto, Renda, RendaCLT } from "@/app/dash/tipos";
import { criarErroDaApi, ErroDeRede, ErroDeSessao } from "./erros";
import { paginaDaApi } from "./pagina";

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

async function erroDaApi(response: Response, padrao: string) {
    const corpo = await response.json().catch(() => null);
    return criarErroDaApi(response.status, corpo?.message, padrao);
}

/** O fetch lança TypeError quando nem chega ao servidor (fora do ar, sem internet ou CORS). */
async function chamar(url: string, opcoes?: RequestInit) {
    try {
        return await fetch(url, opcoes);
    } catch (falha) {
        if (falha instanceof TypeError) {
            throw new ErroDeRede();
        }
        throw falha;
    }
}

//===== AUTH =====

export async function login(email: string, senha: string) {

    const response = await chamar(`${URL_BASE}/auth/login`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ email, senha })
    });

    if (!response.ok) {
        throw await erroDaApi(response, "E-mail ou senha incorretos.");
    }

    const data = await response.json();
    salvarTokens(data.token, data.refreshToken);
}

export async function register(nome: string, email: string, senha: string) {

    const response = await chamar(`${URL_BASE}/auth/register`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({ nome, email, senha })
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível criar a conta. Tente de novo.");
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
        throw new ErroDeSessao();
    }

    const response = await chamar(`${URL_BASE}/auth/refresh`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ refreshToken })
    });

    // Só desloga se a API recusar o refreshToken; uma falha dela (500) não derruba a sessão.
    if (response.status === 401) {
        deslogar();
        throw new ErroDeSessao();
    }

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível renovar sua sessão. Tente de novo.");
    }

    const data = await response.json();
    salvarTokens(data.token, data.refreshToken);
}

/** Fetch autenticado: se o token tiver expirado (401), renova sozinho e tenta de novo uma vez. */
async function fetchAutenticado(url: string, opcoes: RequestInit = {}) {
    const resposta = await chamar(url, { ...opcoes, headers: { ...opcoes.headers, ...cabecalhoAuth() } });

    if (resposta.status !== 401) {
        return resposta;
    }

    await renovarToken();

    const novaResposta = await chamar(url, { ...opcoes, headers: { ...opcoes.headers, ...cabecalhoAuth() } });

    if (novaResposta.status === 401) {
        deslogar();
        throw new ErroDeSessao();
    }

    return novaResposta;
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
        throw await erroDaApi(response, "Não foi possível cadastrar a categoria. Tente de novo.");
    }

    return await response.json();
}

export async function categoriaGetAll() {

    const response = await fetchAutenticado(`${URL_BASE}/categoria`);

    if (response.status === 404) {
        return [];
    }
    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível carregar as categorias.");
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
        throw await erroDaApi(response, "Não foi possível salvar a categoria. Tente de novo.");
    }

    return await response.json();
}

export async function categoriaDeleteById(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/categoria/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível excluir a categoria. Tente de novo.");
    }
}

//===== RENDA =====

type DadosRenda = {
    nome: string;
    descricao: string;
    valorLiquido: number;
    mesReferencia: string;
    mesFim: string | null;
    aplicarAPartirDe?: string;
};

export async function rendaPost(dados: DadosRenda) {

    const response = await fetchAutenticado(`${URL_BASE}/renda`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível cadastrar a renda. Tente de novo.");
    }

    return await response.json();
}

export async function rendaGetAll(pagina: number, tamanho: number) {

    const response = await fetchAutenticado(`${URL_BASE}/renda?pageNumber=${pagina}&pageSize=${tamanho}`);

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível carregar as rendas.");
    }

    return paginaDaApi<Renda>(await response.json());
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
        throw await erroDaApi(response, "Não foi possível salvar a renda. Tente de novo.");
    }

    return await response.json();
}

export async function rendaDeleteById(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/renda/id-renda/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível excluir a renda. Tente de novo.");
    }
}

//===== RENDA CLT =====

// A exclusão de uma renda CLT é a mesma da renda comum (rendaDeleteById).
type DadosRendaCLT = {
    nome: string;
    descricao: string;
    mesReferencia: string;
    mesFim: string | null;
    aplicarAPartirDe?: string;
    salarioBruto: number;
    bonus: number;
    valeRefeicaoDia: number;
    valeTransporteDia: number;
    outraAjudaDeCusto: number;
    outrosDescontos: number;
};

export async function rendaCltPost(dados: DadosRendaCLT) {

    const response = await fetchAutenticado(`${URL_BASE}/renda/clt`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível cadastrar a renda. Tente de novo.");
    }

    return await response.json();
}

export async function rendaCltAjustar(id: string, mes: string, ajuste: { valeRefeicao: number | null; valeTransporte: number | null }) {

    const response = await fetchAutenticado(`${URL_BASE}/renda/clt/id-renda/${id}/ajustes/${mes}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(ajuste)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível salvar o ajuste. Tente de novo.");
    }

    return await response.json();
}

export async function rendaCltGetById(id: string, mes?: string): Promise<RendaCLT> {

    const filtro = mes ? `?mes=${mes}` : "";
    const response = await fetchAutenticado(`${URL_BASE}/renda/clt/id-renda/${id}${filtro}`);

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível carregar a renda.");
    }

    return await response.json();
}

export async function rendaCltPutById(id: string, dados: DadosRendaCLT) {

    const response = await fetchAutenticado(`${URL_BASE}/renda/clt/id-renda/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível salvar a renda. Tente de novo.");
    }

    return await response.json();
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
        throw await erroDaApi(response, "Não foi possível cadastrar o gasto. Tente de novo.");
    }

    return await response.json();
}

export async function gastoGetAll(pagina: number, tamanho: number) {

    const response = await fetchAutenticado(`${URL_BASE}/gasto?pageNumber=${pagina}&pageSize=${tamanho}`);

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível carregar os gastos.");
    }

    return paginaDaApi<Gasto>(await response.json());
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
        throw await erroDaApi(response, "Não foi possível salvar o gasto. Tente de novo.");
    }

    return await response.json();
}

export async function gastoDeleteById(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/gasto/id-gasto/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível excluir o gasto. Tente de novo.");
    }
}

//===== CARTAO =====

type DadosCartao = { nome: string; limite: number; diaFechamento: number; diaVencimento: number; cor: string };

export async function cartaoPost(dados: DadosCartao) {

    const response = await fetchAutenticado(`${URL_BASE}/cartao`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível cadastrar o cartão. Tente de novo.");
    }

    return await response.json();
}

export async function cartaoGetAll(): Promise<Cartao[]> {

    const response = await fetchAutenticado(`${URL_BASE}/cartao`);

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível carregar os cartões.");
    }

    return await response.json();
}

export async function cartaoGetById(id: string): Promise<Cartao> {

    const response = await fetchAutenticado(`${URL_BASE}/cartao/${id}`);

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível carregar o cartão.");
    }

    return await response.json();
}

export async function cartaoPutById(id: string, dados: DadosCartao) {

    const response = await fetchAutenticado(`${URL_BASE}/cartao/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível salvar o cartão. Tente de novo.");
    }

    return await response.json();
}

export async function cartaoDeleteById(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/cartao/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        const padrao = response.status === 409
            ? "Este cartão possui faturas e não pode ser excluído."
            : "Não foi possível excluir o cartão. Tente de novo.";
        throw await erroDaApi(response, padrao);
    }
}

//===== FATURA =====

type DadosCompra = {
    idCartao: string;
    idCategoria: string;
    descricao: string;
    valor: number;
    parcelas: number;
    dataCompra: string;
};

export async function faturaGetByCartao(idCartao: string): Promise<Fatura[]> {

    const response = await fetchAutenticado(`${URL_BASE}/fatura/cartao/${idCartao}`);

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível carregar as faturas.");
    }

    return await response.json();
}

export async function faturaPagar(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/fatura/${id}/pagar`, {
        method: "POST"
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível registrar o pagamento. Tente de novo.");
    }

    return await response.json();
}

export async function compraPost(dados: DadosCompra) {

    const response = await fetchAutenticado(`${URL_BASE}/fatura/compra`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível registrar a compra. Tente de novo.");
    }

    return await response.json();
}

export async function compraDeleteById(idCompra: string) {

    const response = await fetchAutenticado(`${URL_BASE}/fatura/compra/${idCompra}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível excluir a compra. Tente de novo.");
    }
}

//===== ASSINATURA =====

type DadosAssinatura = {
    idCartao: string;
    idCategoria: string;
    descricao: string;
    valor: number;
    primeiraCobranca: string;
};

export async function assinaturaPost(dados: DadosAssinatura) {

    const response = await fetchAutenticado(`${URL_BASE}/assinatura`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dados)
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível registrar a assinatura. Tente de novo.");
    }

    return await response.json();
}

export async function assinaturaGetByCartao(idCartao: string): Promise<Assinatura[]> {

    const response = await fetchAutenticado(`${URL_BASE}/assinatura/cartao/${idCartao}`);

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível carregar as assinaturas.");
    }

    return await response.json();
}

export async function assinaturaDeleteById(id: string) {

    const response = await fetchAutenticado(`${URL_BASE}/assinatura/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível cancelar a assinatura. Tente de novo.");
    }
}

//===== RELATORIO =====

async function buscarRelatorio(caminho: string) {

    const response = await fetchAutenticado(`${URL_BASE}/relatorio/${caminho}`);

    if (!response.ok) {
        throw await erroDaApi(response, "Não foi possível carregar o relatório.");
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
