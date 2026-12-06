import Button from '../ui/Button.jsx';
import { loja } from '../../config/loja.js';
import ilustracaoVeu from '../../assets/origem-veu.svg';
import './Origem.css';

const MARCOS = [
  { ano: '2010', titulo: 'O começo', texto: 'A loja abre as portas para servir a comunidade com artigos religiosos.' },
  { ano: 'Hoje', titulo: 'A mesma essência', texto: 'Cada pessoa continua sendo recebida com atenção, respeito e cuidado.' },
  { ano: 'Sempre', titulo: 'Um compromisso', texto: 'Seguir oferecendo qualidade e bom preço, sem abrir mão do acolhimento.' },
];

export default function Origem() {
  return (
    <section id="origem" tabIndex={-1} className="origem section" aria-labelledby="origem-titulo">
      <div className="container origem__grid">
        <div className="origem__midia reveal--mask">
          <figure className="origem__figura">
            <img
              src={ilustracaoVeu}
              alt="Ilustração de uma mulher com véu, vista de costas, em um ambiente sereno de igreja."
              width="720"
              height="900"
            />
            <figcaption className="origem__legenda">
              Imagem ilustrativa <span aria-hidden="true">·</span> véu e broche
            </figcaption>
          </figure>
          <span className="origem__ano" aria-hidden="true">
            {loja.fundacao}
          </span>
        </div>

        <div className="origem__texto">
          <p className="eyebrow reveal">Nossa origem</p>
          <h2 id="origem-titulo" className="reveal" style={{ '--reveal-delay': '80ms' }}>
            Uma história construída
            <br />
            com a <em className="accent">comunidade</em>.
          </h2>
          <p className="lead reveal" style={{ '--reveal-delay': '150ms' }}>
            A Divine Music está aqui desde {loja.fundacao}. Desde o primeiro dia, a promessa é
            a mesma: oferecer artigos religiosos de qualidade, com um atendimento que faz cada
            pessoa se sentir em casa.
          </p>
          <p className="origem__complemento reveal" style={{ '--reveal-delay': '210ms' }}>
            O tempo passou, a comunidade cresceu e a loja cresceu com ela. O que permanece é o
            cuidado em cada detalhe — da escolha de uma peça à conversa no balcão.
          </p>

          <ul className="origem__marcos">
            {MARCOS.map((marco, indice) => (
              <li
                key={marco.ano}
                className="origem__marco reveal"
                style={{ '--reveal-delay': `${260 + indice * 80}ms` }}
              >
                <span className="origem__marco-ano">{marco.ano}</span>
                <span className="origem__marco-texto">
                  <strong>{marco.titulo}</strong>
                  {marco.texto}
                </span>
              </li>
            ))}
          </ul>

          <div className="origem__acao reveal" style={{ '--reveal-delay': '520ms' }}>
            <Button variant="secondary" to="/#contato">
              Conversar com a loja
            </Button>
          </div>
        </div>
      </div>
    </section>
  );
}
