export function SecaoDoForm({ titulo }: { titulo: string }) {
  return (
    <h3 className="mt-1 border-b border-(--linha) pb-1.5 text-[11px] font-semibold tracking-wide text-(--apagado) uppercase sm:col-span-2">
      {titulo}
    </h3>
  );
}
