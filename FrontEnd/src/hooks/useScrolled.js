import { useEffect, useState } from 'react';

// Indica se a página já saiu do topo, para o cabeçalho ganhar fundo e borda.
export function useScrolled(limite = 24) {
  const [rolou, setRolou] = useState(false);

  useEffect(() => {
    const aoRolar = () => setRolou(window.scrollY > limite);
    aoRolar();
    window.addEventListener('scroll', aoRolar, { passive: true });
    return () => window.removeEventListener('scroll', aoRolar);
  }, [limite]);

  return rolou;
}
