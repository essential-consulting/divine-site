import { useEffect, useId, useRef } from 'react';

// ---------- Constantes do negócio ----------

export const ACESSOS = [
  { valor: 'LOJA', rotulo: 'Loja' },
  { valor: 'BARRACA', rotulo: 'Barraca' },
  { valor: 'AMBOS', rotulo: 'Loja e barraca' },
];

export const CATEGORIAS = [
  'CDs, DVDs e MP3',
  'Pen drives',
  'Bíblias',
  'Métodos e gravatas',
  'Véus e acessórios para bíblias',
  'Acessórios para instrumentos',
  'Acessórios em geral da CCB',
  'Bolsas e maletas',
];

export const CARGOS = [
  'Administrador',
  'Vendedor(a)',
  'Caixa',
  'Estoquista',
  'Responsável de barraca',
  'Voluntário(a)',
];

export const STATUS_BARRACA = [
  { valor: 'ATIVA', rotulo: 'Ativa' },
  { valor: 'INATIVA', rotulo: 'Inativa' },
];

const brl = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
const numero = new Intl.NumberFormat('pt-BR');

// ---------- Formatadores ----------

export function formatarBRL(valor) {
  return brl.format(Number(valor) || 0);
}

export function formatarNumero(valor) {
  return numero.format(Number(valor) || 0);
}

export function formatarCompacto(valor) {
  const total = Number(valor) || 0;
  if (!total) return '—';
  if (total >= 1000) {
    return `R$ ${(total / 1000).toLocaleString('pt-BR', { maximumFractionDigits: 1 })} mil`;
  }
  return `R$ ${total.toLocaleString('pt-BR', { maximumFractionDigits: 0 })}`;
}

export function formatarData(iso) {
  const texto = String(iso || '');
  if (!texto) return '—';
  const [ano, mes, dia] = texto.slice(0, 10).split('-');
  if (!ano || !mes || !dia) return texto;
  return `${dia}/${mes}/${ano}`;
}

export function formatarDataLonga(data = new Date()) {
  return new Intl.DateTimeFormat('pt-BR', {
    weekday: 'long',
    day: '2-digit',
    month: 'long',
    year: 'numeric',
  }).format(data);
}

export function iniciaisDe(nome = '') {
  const partes = nome.trim().split(/\s+/).filter(Boolean);
  if (!partes.length) return '?';
  return `${partes[0][0]}${partes.length > 1 ? partes[partes.length - 1][0] : ''}`.toUpperCase();
}

export function normalizar(texto = '') {
  return texto
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .trim();
}

export function hojeISO() {
  const data = new Date();
  const mes = String(data.getMonth() + 1).padStart(2, '0');
  const dia = String(data.getDate()).padStart(2, '0');
  return `${data.getFullYear()}-${mes}-${dia}`;
}

// ---------- Regras de estoque e acesso ----------

export function situacaoProduto(produto) {
  const quantidade = Number(produto.quantidadeEstoque) || 0;
  const minimo = Number(produto.estoqueMinimo) || 0;
  if (quantidade <= 0) return 'esgotado';
  if (quantidade <= minimo) return 'baixo';
  return 'ok';
}

export function rotuloSituacao(situacao) {
  if (situacao === 'esgotado') return 'Esgotado';
  if (situacao === 'baixo') return 'Estoque baixo';
  return 'Disponível';
}

export function rotuloAcesso(tipo) {
  if (tipo === 'LOJA') return 'Loja';
  if (tipo === 'BARRACA') return 'Barraca';
  return 'Loja e barraca';
}

export function produtoNoAmbiente(produto, ambiente) {
  if (!ambiente) return true;
  if (ambiente.tipo === 'loja') {
    return produto.tipoAcesso === 'LOJA' || produto.tipoAcesso === 'AMBOS';
  }
  return produto.tipoAcesso === 'BARRACA' || produto.tipoAcesso === 'AMBOS';
}

export function vendaNoAmbiente(venda, ambiente) {
  if (!ambiente) return true;
  if (ambiente.tipo === 'loja') return normalizar(venda.local) === 'loja';
  return normalizar(venda.local) === normalizar(ambiente.nome);
}

export function capacidadeEstoque(produtos) {
  return produtos.reduce((total, produto) => {
    const estoque = Number(produto.quantidadeEstoque) || 0;
    const minimo = Number(produto.estoqueMinimo) || 0;
    return total + Math.max(estoque, minimo * 3, 1);
  }, 0);
}

export function contagemPorChave(itens, obterChave) {
  const mapa = new Map();
  for (const item of itens) {
    const chave = obterChave(item) || 'Sem categoria';
    mapa.set(chave, (mapa.get(chave) || 0) + 1);
  }
  return [...mapa.entries()]
    .map(([rotulo, total]) => ({ rotulo, total }))
    .sort((a, b) => b.total - a.total);
}

// ---------- Ícones ----------

const CAMINHOS_ICONES = {
  macro: (
    <>
      <path d="M4 5h7v6H4zM13 5h7v10h-7zM4 13h7v6H4zM13 17h7v2h-7z" />
    </>
  ),
  caixa: (
    <>
      <path d="m12 3 8 4.5v9L12 21l-8-4.5v-9L12 3Z" />
      <path d="m4 7.5 8 4.5 8-4.5" />
      <path d="M12 12v9" />
    </>
  ),
  venda: (
    <>
      <path d="M4 19V5" />
      <path d="M4 19h16" />
      <path d="m7 15 4-5 3 3 5-7" />
    </>
  ),
  equipe: (
    <>
      <circle cx="9" cy="8" r="3.2" />
      <path d="M3.5 20c0-3.1 2.4-5.2 5.5-5.2s5.5 2.1 5.5 5.2" />
      <path d="M16 5.4a3 3 0 0 1 0 5.4M17.5 14.9c2 .6 3.5 2.3 3.5 5.1" />
    </>
  ),
  barraca: (
    <>
      <path d="M12 4 3 20h18L12 4Z" />
      <path d="M12 4v16" />
      <path d="m8 12-5 8M16 12l5 8" />
    </>
  ),
  relatorio: (
    <>
      <path d="M6 3h8l4 4v14H6z" />
      <path d="M14 3v4h4" />
      <path d="M9 12h6M9 16h6" />
    </>
  ),
  loja: (
    <>
      <path d="M4 9V6l2-2h12l2 2v3" />
      <path d="M4 9h16v11H4z" />
      <path d="M9 20v-6h6v6" />
      <path d="M4 9c0 1.5 1.2 2.6 2.7 2.6S9.4 10.5 9.4 9c0 1.5 1.2 2.6 2.7 2.6s2.7-1.1 2.7-2.6c0 1.5 1.2 2.6 2.7 2.6S20 10.5 20 9" />
    </>
  ),
  ajustes: (
    <>
      <path d="M4 6h16M4 12h16M4 18h16" />
      <circle cx="9" cy="6" r="2" />
      <circle cx="15" cy="12" r="2" />
      <circle cx="8" cy="18" r="2" />
    </>
  ),
  sair: (
    <>
      <path d="M15 4h4a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1h-4" />
      <path d="m10 8-4 4 4 4" />
      <path d="M6 12h9" />
    </>
  ),
  menu: <path d="M4 7h16M4 12h16M4 17h16" />,
  mais: <path d="M12 5v14M5 12h14" />,
  editar: (
    <>
      <path d="M4 20h4L19 9l-4-4L4 16v4Z" />
      <path d="m13.5 6.5 4 4" />
    </>
  ),
  lixeira: (
    <>
      <path d="M4 7h16" />
      <path d="M9 7V4h6v3" />
      <path d="m6 7 1 13h10l1-13" />
      <path d="M10 11v5M14 11v5" />
    </>
  ),
  busca: (
    <>
      <circle cx="10.5" cy="10.5" r="6.5" />
      <path d="m15.5 15.5 5 5" />
    </>
  ),
  alerta: (
    <>
      <path d="M12 3 2.5 20h19L12 3Z" />
      <path d="M12 9v5" />
      <circle cx="12" cy="17.5" r="0.7" fill="currentColor" stroke="none" />
    </>
  ),
  seta: <path d="m15 18-6-6 6-6" />,
  check: <path d="m5 13 4 4L19 7" />,
  trocar: (
    <>
      <path d="M4 8h13l-3-3" />
      <path d="M20 16H7l3 3" />
    </>
  ),
  download: (
    <>
      <path d="M12 4v11" />
      <path d="m7 10 5 5 5-5" />
      <path d="M5 20h14" />
    </>
  ),
  calendario: (
    <>
      <rect x="3" y="5" width="18" height="16" rx="2" />
      <path d="M8 3v4M16 3v4M3 10h18" />
    </>
  ),
  sino: (
    <>
      <path d="M18 8a6 6 0 1 0-12 0c0 6-2 7-2 7h16s-2-1-2-7" />
      <path d="M10.3 20a2 2 0 0 0 3.4 0" />
    </>
  ),
};

export function Icone({ nome, tamanho = 20 }) {
  return (
    <svg
      viewBox="0 0 24 24"
      width={tamanho}
      height={tamanho}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.7"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
      focusable="false"
    >
      {CAMINHOS_ICONES[nome]}
    </svg>
  );
}

// ---------- Componentes de apoio ----------

export function SeloAcesso({ tipo }) {
  const tom = tipo === 'LOJA' ? 'loja' : tipo === 'BARRACA' ? 'barraca' : 'ambos';
  return <span className={`pbadge pbadge--acesso-${tom}`}>{rotuloAcesso(tipo)}</span>;
}

export function SeloStatus({ status }) {
  const ativo = status !== false;
  return (
    <span className={`pbadge ${ativo ? 'pbadge--ok' : 'pbadge--off'}`}>
      {ativo ? 'Ativo' : 'Inativo'}
    </span>
  );
}

export function EstadoVazio({ children }) {
  return <p className="pempty">{children}</p>;
}

export function Modal({ aberto, titulo, descricao, onFechar, children, largura = 'normal' }) {
  const tituloId = useId();
  const caixaRef = useRef(null);

  useEffect(() => {
    if (!aberto) return undefined;

    const aoTeclar = (event) => {
      if (event.key === 'Escape') onFechar();
    };

    document.addEventListener('keydown', aoTeclar);
    document.body.classList.add('pmodal-aberto');
    caixaRef.current?.focus();

    return () => {
      document.removeEventListener('keydown', aoTeclar);
      document.body.classList.remove('pmodal-aberto');
    };
  }, [aberto, onFechar]);

  if (!aberto) return null;

  return (
    <div
      className="pmodal"
      role="presentation"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) onFechar();
      }}
    >
      <div
        className={`pmodal__caixa pmodal__caixa--${largura}`}
        role="dialog"
        aria-modal="true"
        aria-labelledby={tituloId}
        tabIndex={-1}
        ref={caixaRef}
      >
        <header className="pmodal__head">
          <div>
            <h2 id={tituloId} className="pmodal__titulo">
              {titulo}
            </h2>
            {descricao && <p className="pmodal__desc">{descricao}</p>}
          </div>
          <button type="button" className="pmodal__fechar" onClick={onFechar} aria-label="Fechar">
            ×
          </button>
        </header>
        <div className="pmodal__corpo">{children}</div>
      </div>
    </div>
  );
}
