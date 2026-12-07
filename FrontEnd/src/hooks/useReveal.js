import { useEffect } from 'react';

// Ativa as animações de entrada conforme os elementos aparecem na tela.
// Reexecuta a cada troca de rota (o parâmetro `key` é o pathname).
// Com prefers-reduced-motion, todo o conteúdo aparece imediatamente.
export function useReveal(key) {
  useEffect(() => {
    const elementos = Array.from(
      document.querySelectorAll(
        '.reveal:not(.is-visible), .reveal--fade:not(.is-visible), .reveal--mask:not(.is-visible), .reveal--scale:not(.is-visible)',
      ),
    );
    if (elementos.length === 0) return undefined;

    const reduzir = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (reduzir) {
      elementos.forEach((el) => el.classList.add('is-visible'));
      return undefined;
    }

    const observador = new IntersectionObserver(
      (entradas) => {
        entradas.forEach((entrada) => {
          if (!entrada.isIntersecting) return;
          entrada.target.classList.add('is-visible');
          observador.unobserve(entrada.target);
        });
      },
      { rootMargin: '0px 0px -10% 0px', threshold: 0.08 },
    );

    elementos.forEach((el) => observador.observe(el));
    return () => observador.disconnect();
  }, [key]);
}
