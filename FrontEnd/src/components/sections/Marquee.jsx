import './Marquee.css';

const ITENS = [
  'Véus',
  'Broches de véu',
  'Bolsas',
  'Maletas',
  'Pastas',
  'Gravatas',
  'Bíblias e capas',
  'CDs e DVDs',
  'Acessórios',
];

function Grupo({ duplicado = false }) {
  return (
    <ul className="marquee__grupo" aria-hidden={duplicado || undefined}>
      {ITENS.map((item) => (
        <li key={item} className="marquee__item">
          <span className="marquee__marca" aria-hidden="true">
            ✦
          </span>
          {item}
        </li>
      ))}
    </ul>
  );
}

export default function Marquee() {
  return (
    <div className="marquee" role="group" aria-label="Categorias da loja Divine Music">
      <div className="marquee__trilha">
        <Grupo />
        <Grupo duplicado />
      </div>
    </div>
  );
}
