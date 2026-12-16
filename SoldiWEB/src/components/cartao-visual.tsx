import { useState, type PointerEvent } from "react";
import "./cartao-visual.css";

const INCLINACAO_HORIZONTAL = 28;
const INCLINACAO_VERTICAL = 20;
const RETO = { x: 0, y: 0 };

export function CartaoVisual({ nome, cor }: { nome: string; cor: string }) {
  const [virado, setVirado] = useState(false);
  const [inclinacao, setInclinacao] = useState(RETO);

  function inclinar(evento: PointerEvent<HTMLDivElement>) {
    if (evento.pointerType === "touch" || matchMedia("(prefers-reduced-motion: reduce)").matches) return;
    const area = evento.currentTarget.getBoundingClientRect();
    setInclinacao({
      x: -((evento.clientY - area.top) / area.height - 0.5) * INCLINACAO_VERTICAL,
      y: ((evento.clientX - area.left) / area.width - 0.5) * INCLINACAO_HORIZONTAL,
    });
  }

  return (
    <div className="cartao-cena w-full max-w-90" onPointerMove={inclinar} onPointerLeave={() => setInclinacao(RETO)}>
      <button
        type="button"
        aria-label={`Virar o cartão ${nome}`}
        aria-pressed={virado}
        onClick={() => setVirado(!virado)}
        className="cartao-giro"
        style={{ transform: `rotateX(${inclinacao.x}deg) rotateY(${inclinacao.y + (virado ? 180 : 0)}deg)` }}
      >
        <span className="cartao-face" style={{ background: cor }}>
          <span className="cartao-bola -top-[40%] -right-[20%] w-[68%]" />
          <span className="cartao-bola right-[9%] -bottom-[50%] w-1/2 [animation-delay:-3s]" />
          <span className="absolute top-[9%] right-[7%] left-[7%] truncate text-xl font-semibold">{nome}</span>
          <span className="absolute top-[36%] left-[7%] h-[31px] w-[42px] overflow-hidden rounded-md bg-[#fac775]">
            <span className="absolute inset-x-0 top-[15px] h-px bg-[#854f0b]" />
            <span className="absolute inset-y-0 left-[14px] w-[14px] border-x border-[#854f0b]" />
          </span>
          {[7, 29.5, 52, 74.5].map((left) => (
            <span key={left} className="cartao-dado top-[62%] h-4 w-[18.5%]" style={{ left: `${left}%` }} />
          ))}
          <span className="cartao-dado bottom-[9%] left-[7%] h-3 w-[42%]" />
          <span className="cartao-dado right-[7%] bottom-[9%] h-3 w-[15%]" />
          <span className="cartao-brilho" />
        </span>
        <span className="cartao-face cartao-verso" style={{ background: cor }}>
          <span className="absolute inset-x-0 top-[13%] h-[19%] bg-black/55" />
          <span className="cartao-dado top-[45%] left-[7%] h-[30px] w-[62%]" />
          <span className="cartao-dado top-[45%] right-[7%] h-[30px] w-[18%]" />
          <span className="cartao-dado bottom-[12%] left-[7%] h-2.5 w-1/2" />
        </span>
      </button>
    </div>
  );
}
