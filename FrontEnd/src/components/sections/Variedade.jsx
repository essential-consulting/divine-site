import ProductIcon from '../art/ProductIcon.jsx';
import './Variedade.css';

// Categorias conforme os produtos da loja (fachada e descrição do projeto).
const CATEGORIAS = [
  { icone: 'veu', nome: 'Véus e broches', texto: 'Véus em renda e broches delicados para acompanhar cada celebração.' },
  { icone: 'bolsa', nome: 'Bolsas e maletas', texto: 'Bolsas, maletas e pastas para organizar o dia a dia com elegância.' },
  { icone: 'gravata', nome: 'Gravatas', texto: 'Gravatas para o culto e para os compromissos de cada dia.' },
  { icone: 'biblia', nome: 'Bíblias e capas', texto: 'Bíblias, métodos e capas para Bíblias e instrumentos.' },
  { icone: 'musica', nome: 'Música', texto: 'CDs, DVDs, MP3 e pen drives para levar a música com você.' },
  { icone: 'acessorio', nome: 'Acessórios', texto: 'Acessórios em geral da CCB, escolhidos com atenção aos detalhes.' },
];

export default function Variedade() {
  return (
    <section id="sobre" tabIndex={-1} className="variedade section" aria-labelledby="variedade-titulo">
      <div className="container">
        <div className="variedade__cabeca">
          <div className="variedade__cabeca-texto">
            <p className="eyebrow reveal">O que você encontra</p>
            <h2 id="variedade-titulo" className="reveal" style={{ '--reveal-delay': '90ms' }}>
              Uma curadoria para
              <br />
              a sua <em className="accent">fé</em>.
            </h2>
          </div>
          <p className="lead variedade__apoio reveal" style={{ '--reveal-delay': '180ms' }}>
            Cada peça é escolhida pensando no conforto, na beleza e no cuidado com quem entra
            na loja. Do véu ao acessório, tudo tem um propósito.
          </p>
        </div>

        <ul className="variedade__grid">
          {CATEGORIAS.map((categoria, indice) => (
            <li
              key={categoria.nome}
              className="variedade__item reveal"
              style={{ '--reveal-delay': `${indice * 70}ms` }}
            >
              <span className="variedade__numero" aria-hidden="true">
                {String(indice + 1).padStart(2, '0')}
              </span>
              <span className="variedade__icone" aria-hidden="true">
                <ProductIcon name={categoria.icone} />
              </span>
              <h3>{categoria.nome}</h3>
              <p>{categoria.texto}</p>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
