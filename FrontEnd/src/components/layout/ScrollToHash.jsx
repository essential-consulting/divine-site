import { useEffect } from 'react';
import { useLocation } from 'react-router-dom';

// Rola até a âncora (#sobre, #contato) ou volta ao topo ao trocar de página.
export default function ScrollToHash() {
  const { pathname, hash } = useLocation();

  useEffect(() => {
    if (hash) {
      const alvo = document.getElementById(decodeURIComponent(hash.slice(1)));
      if (alvo) {
        const reduzir = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        alvo.scrollIntoView({ behavior: reduzir ? 'auto' : 'smooth', block: 'start' });
        alvo.focus({ preventScroll: true });
        return;
      }
    }
    window.scrollTo(0, 0);
  }, [pathname, hash]);

  return null;
}
