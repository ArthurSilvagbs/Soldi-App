const caminhos = {
  dashboard: "M3 17l6-6 4 4 8-8M15 7h6v6",
  painel: "M4 4h16a1 1 0 011 1v14a1 1 0 01-1 1H4a1 1 0 01-1-1V5a1 1 0 011-1zM9 4v16",
  sol: "M12 8a4 4 0 100 8 4 4 0 000-8zM12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4",
  lua: "M21 13A9 9 0 1111 3a7 7 0 0010 10z",
  calendario: "M5 5h14a2 2 0 012 2v12a2 2 0 01-2 2H5a2 2 0 01-2-2V7a2 2 0 012-2zM16 3v4M8 3v4M3 11h18",
  etiqueta: "M3 11V4a1 1 0 011-1h7l9 9-9 9-9-9z",
  recibo: "M6 3h12v18l-3-2-3 2-3-2-3 2zM9 8h6M9 12h6",
  sair: "M9 4H5a1 1 0 00-1 1v14a1 1 0 001 1h4M15 8l4 4-4 4M19 12H9",
  seta: "M6 9l6 6 6-6",
  primeira: "M18 17l-5-5 5-5M11 17l-5-5 5-5",
  anterior: "M15 6l-6 6 6 6",
  proxima: "M9 6l6 6-6 6",
  ultima: "M6 17l5-5-5-5M13 17l5-5-5-5",
  carteira: "M4 6h14a1 1 0 011 1v2M4 6a2 2 0 00-2 2v10a2 2 0 002 2h15a1 1 0 001-1v-9a1 1 0 00-1-1H4a2 2 0 01-2-2zM16 14.5h.01",
  cartao: "M4 5h16a2 2 0 012 2v10a2 2 0 01-2 2H4a2 2 0 01-2-2V7a2 2 0 012-2zM2 10h20M6 15h4",
  lapis: "M4 20h4L19 9l-4-4L4 16v4zM13.5 6.5l4 4",
  lixeira: "M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v5M14 11v5",
  fechar: "M6 6l12 12M18 6L6 18",
  olho: "M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8zM12 9a3 3 0 100 6 3 3 0 000-6z",
  olhoRiscado:
    "M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19M14.12 14.12a3 3 0 11-4.24-4.24M1 1l22 22",
};

export function Icone({ nome }: { nome: keyof typeof caminhos }) {
  return (
    <svg
      width="17"
      height="17"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.7"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      <path d={caminhos[nome]} />
    </svg>
  );
}
