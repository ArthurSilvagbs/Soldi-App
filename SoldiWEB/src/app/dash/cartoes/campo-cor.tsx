const CORES = [
  { nome: "Roxo", valor: "#534AB7" },
  { nome: "Azul", valor: "#185FA5" },
  { nome: "Verde", valor: "#0F6E56" },
  { nome: "Laranja", valor: "#B4480F" },
  { nome: "Vermelho", valor: "#A32D2D" },
  { nome: "Rosa", valor: "#993556" },
  { nome: "Dourado", valor: "#854F0B" },
  { nome: "Grafite", valor: "#444441" },
];

export const COR_PADRAO = CORES[0].valor;

export function CampoCor({ cor, aoMudar }: { cor: string; aoMudar: (cor: string) => void }) {
  return (
    <fieldset className="text-[13px] font-medium sm:col-span-2">
      <legend>Cor</legend>
      <div className="mt-2.5 flex flex-wrap gap-3">
        {CORES.map(({ nome, valor }) => (
          <label key={valor} title={nome} className="cursor-pointer">
            <input
              type="radio"
              name="cor"
              aria-label={nome}
              value={valor}
              checked={cor === valor}
              onChange={() => aoMudar(valor)}
              className="peer sr-only"
            />
            <span
              aria-hidden="true"
              style={{ background: valor }}
              className="block size-8 rounded-full ring-offset-2 ring-offset-(--cartao) peer-checked:ring-2 peer-checked:ring-(--texto) peer-focus-visible:ring-3 peer-focus-visible:ring-(--destaque)"
            />
          </label>
        ))}
      </div>
    </fieldset>
  );
}
