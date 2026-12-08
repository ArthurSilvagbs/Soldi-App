const moeda = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

export const MESES = ["Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"];

export const MESES_POR_EXTENSO = [
  "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
  "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
];

export const reais = (valor: number) => moeda.format(valor);

/** "2026-12-01" -> "Dez/2026". */
export const mesAno = (data: string) => {
  const [ano, mes] = data.split("-").map(Number);
  return `${MESES[mes - 1]}/${ano}`;
};

/** "2026-12-07" -> "07/12/2026". */
export const dataCompleta = (data: string) => data.split("-").reverse().join("/");
