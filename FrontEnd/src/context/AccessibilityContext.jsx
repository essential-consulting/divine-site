import {
  createContext,
  useCallback,
  useContext,
  useLayoutEffect,
  useMemo,
  useState,
} from 'react';

const CHAVE_FONTE = 'divine-music:escala-fonte';
const CHAVE_TEMA = 'divine-music:tema';
const TAMANHO_BASE = 17;

export const ESCALAS_FONTE = [
  { id: 'padrao', rotulo: 'Padrão', fator: 1 },
  { id: 'grande', rotulo: 'Grande', fator: 1.12 },
  { id: 'maior', rotulo: 'Maior', fator: 1.25 },
  { id: 'maxima', rotulo: 'Máxima', fator: 1.4 },
];

export const TEMAS = [
  {
    id: 'claro',
    rotulo: 'Claro',
    descricao: 'Papel quente com detalhes em dourado.',
    cor: '#f7f4ee',
    detalhe: '#0a0a0b',
  },
  {
    id: 'escuro',
    rotulo: 'Escuro',
    descricao: 'Fundos profundos e texto claro.',
    cor: '#0b0b0e',
    detalhe: '#f2d24f',
  },
  {
    id: 'contraste',
    rotulo: 'Alto contraste',
    descricao: 'Preto puro, texto branco e bordas fortes.',
    cor: '#000000',
    detalhe: '#ffe14d',
  },
];

const CORES_NAVEGADOR = {
  claro: '#0a0a0b',
  escuro: '#0b0b0e',
  contraste: '#000000',
};

const AccessibilityContext = createContext(null);

function lerEscalaSalva() {
  try {
    const salvo = localStorage.getItem(CHAVE_FONTE);
    return ESCALAS_FONTE.some((escala) => escala.id === salvo) ? salvo : 'padrao';
  } catch {
    return 'padrao';
  }
}

function lerTemaSalvo() {
  try {
    const salvo = localStorage.getItem(CHAVE_TEMA);
    return TEMAS.some((tema) => tema.id === salvo) ? salvo : 'claro';
  } catch {
    return 'claro';
  }
}

function aplicarTemaNaPagina(tema) {
  const raiz = document.documentElement;
  raiz.dataset.tema = tema;

  const meta = document.querySelector('meta[name="theme-color"]');
  if (meta) meta.setAttribute('content', CORES_NAVEGADOR[tema] || CORES_NAVEGADOR.claro);
}

export function AccessibilityProvider({ children }) {
  const [nivel, setNivel] = useState(lerEscalaSalva);
  const [tema, setTema] = useState(lerTemaSalvo);

  const indice = Math.max(
    0,
    ESCALAS_FONTE.findIndex((escala) => escala.id === nivel),
  );
  const escala = ESCALAS_FONTE[indice];

  useLayoutEffect(() => {
    document.documentElement.style.fontSize = `${TAMANHO_BASE * escala.fator}px`;
    document.documentElement.dataset.fonte = escala.id;

    try {
      localStorage.setItem(CHAVE_FONTE, escala.id);
    } catch {
      /* sem armazenamento: a escolha vale só para esta aba */
    }
  }, [escala]);

  useLayoutEffect(() => {
    aplicarTemaNaPagina(tema);

    try {
      localStorage.setItem(CHAVE_TEMA, tema);
    } catch {
      /* sem armazenamento: a escolha vale só para esta aba */
    }
  }, [tema]);

  const aumentar = useCallback(() => {
    setNivel((atual) => {
      const atualIndice = ESCALAS_FONTE.findIndex((item) => item.id === atual);
      return ESCALAS_FONTE[Math.min(ESCALAS_FONTE.length - 1, atualIndice + 1)].id;
    });
  }, []);

  const diminuir = useCallback(() => {
    setNivel((atual) => {
      const atualIndice = ESCALAS_FONTE.findIndex((item) => item.id === atual);
      return ESCALAS_FONTE[Math.max(0, atualIndice - 1)].id;
    });
  }, []);

  const redefinir = useCallback(() => setNivel('padrao'), []);

  const redefinirTema = useCallback(() => setTema('claro'), []);

  const value = useMemo(
    () => ({
      nivel,
      escala,
      escalas: ESCALAS_FONTE,
      podeAumentar: indice < ESCALAS_FONTE.length - 1,
      podeDiminuir: indice > 0,
      setNivel,
      aumentar,
      diminuir,
      redefinir,
      tema,
      temas: TEMAS,
      setTema,
      redefinirTema,
    }),
    [nivel, escala, indice, aumentar, diminuir, redefinir, tema, redefinirTema],
  );

  return (
    <AccessibilityContext.Provider value={value}>{children}</AccessibilityContext.Provider>
  );
}

export function useAccessibility() {
  const contexto = useContext(AccessibilityContext);

  if (!contexto) {
    throw new Error('useAccessibility deve ser usado dentro de AccessibilityProvider');
  }

  return contexto;
}
