const moeda = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

export const MESES = ["Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"];

export const reais = (valor: number) => moeda.format(valor);

/** "2026-12-07" -> "7 Dez". Não usa Date para o fuso não voltar um dia. */
export const diaMes = (data: string) => {
  const [, mes, dia] = data.split("-").map(Number);
  return `${dia} ${MESES[mes - 1]}`;
};
