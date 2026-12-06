import { useEffect, useState } from 'react';

// Descobre qual seção está sob o cabeçalho enquanto a página rola.
// Usado para mover a linha indicadora do menu entre as seções da Home.
export function useActiveSection(ids, enabled = true) {
  const [ativa, setAtiva] = useState(ids[0]);

  useEffect(() => {
    if (!enabled) return undefined;

    let frame = 0;

    const calcular = () => {
      frame = 0;
      const limite = 140;
      let atual = ids[0];

      ids.forEach((id) => {
        const el = document.getElementById(id);
        if (el && el.getBoundingClientRect().top <= limite) atual = id;
      });

      const noFim =
        window.innerHeight + window.scrollY >=
        document.documentElement.scrollHeight - 4;
      if (noFim) atual = ids[ids.length - 1];

      setAtiva((anterior) => (anterior === atual ? anterior : atual));
    };

    const agendar = () => {
      if (!frame) frame = window.requestAnimationFrame(calcular);
    };

    calcular();
    window.addEventListener('scroll', agendar, { passive: true });
    window.addEventListener('resize', agendar);
    window.addEventListener('hashchange', agendar);

    return () => {
      if (frame) window.cancelAnimationFrame(frame);
      window.removeEventListener('scroll', agendar);
      window.removeEventListener('resize', agendar);
      window.removeEventListener('hashchange', agendar);
    };
  }, [enabled, ids]);

  return ativa;
}
