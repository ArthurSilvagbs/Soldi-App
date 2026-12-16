const FORMAS = [
  { valor: "AVISTA", nome: "À vista" },
  { valor: "PARCELADO", nome: "Parcelado" },
  { valor: "ASSINATURA", nome: "Assinatura" },
] as const;

export type Forma = (typeof FORMAS)[number]["valor"];

export function CampoForma({ forma, aoMudar }: { forma: Forma; aoMudar: (forma: Forma) => void }) {
  return (
    <fieldset className="text-[13px] font-medium sm:col-span-2">
      <legend>Forma de pagamento</legend>
      <div className="mt-1.5 grid grid-cols-3 gap-1 rounded-lg border border-(--linha) bg-(--suave) p-1">
        {FORMAS.map(({ valor, nome }) => (
          <label key={valor} className="cursor-pointer">
            <input
              type="radio"
              name="forma"
              value={valor}
              checked={forma === valor}
              onChange={() => aoMudar(valor)}
              className="peer sr-only"
            />
            <span className="block rounded-md py-2 text-center text-(--apagado) peer-checked:bg-(--destaque) peer-checked:text-white peer-focus-visible:ring-3 peer-focus-visible:ring-(--destaque-fundo)">
              {nome}
            </span>
          </label>
        ))}
      </div>
    </fieldset>
  );
}
