import Button from '../ui/Button.jsx';
import { loja, anosDeHistoria } from '../../config/loja.js';
import fotoLoja from '../../assets/ccb-hero.jpg';
import './Hero.css';

export default function Hero() {
  return (
    <section id="inicio" className="hero" aria-labelledby="hero-titulo">
      <div className="hero__fundo" aria-hidden="true">
        <span className="hero__palavra">Divine</span>
        <span className="hero__arco" />
      </div>

      <div className="container hero__grid">
        <div className="hero__texto">
          <p className="eyebrow hero__eyebrow">
            Artigos religiosos <span aria-hidden="true">·</span> desde {loja.fundacao}
          </p>

          <h1 id="hero-titulo" className="hero__titulo">
            <span className="line-mask">
              <span style={{ '--line-delay': '90ms' }}>A beleza do</span>
            </span>{' '}
            <span className="line-mask">
              <span style={{ '--line-delay': '190ms' }}>
                <em className="accent">cuidado</em> em
              </span>
            </span>{' '}
            <span className="line-mask">
              <span style={{ '--line-delay': '290ms' }}>cada detalhe.</span>
            </span>
          </h1>

          <p className="hero__lead reveal" style={{ '--reveal-delay': '420ms' }}>
            Véus, broches, bolsas, maletas, gravatas e acessórios escolhidos para acompanhar
            a sua fé nos cultos e em todos os momentos. Uma loja feita de pessoas para pessoas.
          </p>

          <div className="hero__acoes reveal" style={{ '--reveal-delay': '520ms' }}>
            <Button to="/#sobre">Conheça a loja</Button>
            <Button variant="secondary" className="btn--legivel" to="/#contato">
              Fale conosco
            </Button>
          </div>

          <dl className="hero__dados reveal" style={{ '--reveal-delay': '620ms' }}>
            <div>
              <dt>Desde</dt>
              <dd>{loja.fundacao}</dd>
            </div>
            <div>
              <dt>História</dt>
              <dd>{anosDeHistoria} anos</dd>
            </div>
            <div>
              <dt>Atendimento</dt>
              <dd>Presencial</dd>
            </div>
          </dl>
        </div>

        <div className="hero__midia reveal--scale" style={{ '--reveal-delay': '260ms' }}>
          <figure className="hero__figura">
            <div className="hero__moldura">
              <img
                src={fotoLoja}
                alt="Interior da loja Divine Music: véus à esquerda, bolsas e maletas à direita e artigos religiosos ao fundo."
                width="765"
                height="1020"
                fetchpriority="high"
              />
            </div>
            <figcaption className="hero__selo">
              <span className="hero__selo-rotulo">Nossa loja</span>
              <span className="hero__selo-frase">Um espaço para servir com carinho.</span>
            </figcaption>
          </figure>
        </div>
      </div>

      <a className="hero__rolar" href="#sobre" aria-label="Role para descobrir a loja">
        <span className="hero__rolar-linha" aria-hidden="true" />
        <span>Role para descobrir</span>
      </a>
    </section>
  );
}
