const MENSAGEM_REDE = "Sem conexão com o servidor. Confira sua internet e tente de novo.";
const MENSAGEM_SESSAO = "Sua sessão expirou. Entre de novo.";
const MENSAGEM_INESPERADA = "Algo inesperado aconteceu. Tente de novo.";
const MENSAGEM_SERVIDOR = "Algo deu errado do nosso lado. Tente de novo em instantes.";
const MENSAGEM_DADOS = "Confira os dados informados e tente de novo.";
const MENSAGEM_PERMISSAO = "Você não tem permissão para fazer isso.";
const MENSAGEM_NAO_ENCONTRADO = "Não encontramos este registro. Ele pode ter sido excluído; atualize a página.";
const MENSAGEM_MUITAS_TENTATIVAS = "Muitas tentativas seguidas. Espere um instante e tente de novo.";

const TRADUCOES: [RegExp, string][] = [
  [/menor que 0/i, "O valor precisa ser maior que zero."],
  [/possui gastos/i, "Esta categoria tem gastos cadastrados. Mude ou exclua esses gastos antes de excluí-la."],
  [/já existe uma categoria/i, "Você já tem uma categoria com este nome."],
  [/novo nome é igual/i, "Esse já é o nome atual da categoria."],
  [/email informado já existe/i, "Já existe uma conta com este e-mail. Tente entrar ou use outro e-mail."],
];

const TEXTO_TECNICO = /requisi|rota n|método http|recurso n|tipo de conte|parâmetro|restrição de dados/i;
const CAMPO_E_MENSAGEM = /^([\w.]+): (.+)$/;

export class ErroParaUsuario extends Error {}

export class ErroDeRede extends ErroParaUsuario {
  constructor() {
    super(MENSAGEM_REDE);
  }
}

export class ErroDeSessao extends ErroParaUsuario {
  constructor() {
    super(MENSAGEM_SESSAO);
  }
}

export class ErroDaApi extends ErroParaUsuario {
  status: number;
  campos: Record<string, string>;

  constructor(status: number, mensagem: string, campos: Record<string, string> = {}) {
    super(mensagem);
    this.status = status;
    this.campos = campos;
  }
}

function extrairCampos(texto: string) {
  const campos: Record<string, string> = {};

  for (const parte of texto.split("; ")) {
    const achado = CAMPO_E_MENSAGEM.exec(parte);
    if (!achado) return null;
    const nome = achado[1].split(".").pop() ?? achado[1];
    campos[nome] ??= achado[2];
  }

  return campos;
}

function textoParaUsuario(status: number, texto: string, padrao: string) {
  const traduzido = TRADUCOES.find(([regra]) => regra.test(texto));
  if (traduzido) return traduzido[1];
  if (status === 401) return padrao;
  if (status === 403) return MENSAGEM_PERMISSAO;
  if (status === 404) return MENSAGEM_NAO_ENCONTRADO;
  if (status === 429) return MENSAGEM_MUITAS_TENTATIVAS;
  if (status >= 500) return MENSAGEM_SERVIDOR;
  if (!texto || TEXTO_TECNICO.test(texto)) return status === 400 ? MENSAGEM_DADOS : padrao;
  return texto;
}

export function criarErroDaApi(status: number, mensagemDaApi: unknown, padrao: string) {
  const texto = typeof mensagemDaApi === "string" ? mensagemDaApi.trim() : "";

  if (status === 400 && texto) {
    const campos = extrairCampos(texto);
    if (campos) return new ErroDaApi(status, MENSAGEM_DADOS, campos);
  }

  return new ErroDaApi(status, textoParaUsuario(status, texto, padrao));
}

export function camposDoErro(erro: unknown) {
  return erro instanceof ErroDaApi ? erro.campos : {};
}

export function mensagemDeErro(erro: unknown) {
  if (erro instanceof ErroParaUsuario) return erro.message;
  console.error(erro);
  return MENSAGEM_INESPERADA;
}
