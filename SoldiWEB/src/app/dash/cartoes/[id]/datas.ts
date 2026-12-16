const dataLocal = (data: Date) => data.toLocaleDateString("sv-SE");

export const hoje = () => dataLocal(new Date());

function diaSeguinteAoFechamento(diaFechamento: number, ano: number, mes: number) {
  const ultimoDia = new Date(ano, mes + 1, 0).getDate();
  return dataLocal(new Date(ano, mes, Math.min(diaFechamento, ultimoDia) + 1));
}

export function melhorDiaParaCompra(diaFechamento: number) {
  const agora = new Date();
  const opcoes = [-1, 0, 1].map((avanco) => diaSeguinteAoFechamento(diaFechamento, agora.getFullYear(), agora.getMonth() + avanco));
  return opcoes.find((data) => data >= hoje()) ?? opcoes[2];
}
