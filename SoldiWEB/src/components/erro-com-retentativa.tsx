export function ErroComRetentativa({ mensagem, aoTentar, className = "" }: { mensagem: string; aoTentar: () => void; className?: string }) {
  return (
    <div role="alert" className={`flex flex-wrap items-center gap-3 text-[13px] ${className}`}>
      <p className="text-(--ruim)">{mensagem}</p>
      <button type="button" onClick={aoTentar} className="rounded-lg bg-(--suave) px-3 py-1.5 font-semibold hover:brightness-95">
        Tentar de novo
      </button>
    </div>
  );
}
