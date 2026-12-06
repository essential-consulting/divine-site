import Button from '../ui/Button.jsx';
import fotoCcb from '../../assets/ccb-templo.jpg';
import './Visita.css';

// Horários de referência dos cultos da CCB: terça, quarta, sexta e sábado à noite,
// domingo no fim da tarde. Podem variar conforme a congregação.
const CULTOS = [
  { dia: 'Terça-feira', horario: '19h30' },
  { dia: 'Quarta-feira', horario: '19h30' },
  { dia: 'Sexta-feira', horario: '19h30' },
  { dia: 'Sábado', horario: '19h30' },
  { dia: 'Domingo', horario: '18h30' },
];

export default function Visita() {
  return (
    <section
      id="visita"
      tabIndex={-1}
      className="visita section surface-dark grain"
      aria-labelledby="visita-titulo"
    >
      <div className="container visita__grid">
        <div className="visita__midia reveal--mask">
          <figure className="visita__figura">
            <img
              src={fotoCcb}
              alt="Fachada de uma casa de oração da Congregação Cristã no Brasil."
              width="1400"
              height="1050"
              loading="lazy"
            />
            <figcaption className="visita__legenda">
              Congregação Cristã no Brasil <span aria-hidden="true">·</span> imagem ilustrativa
            </figcaption>
          </figure>
          <span className="visita__selo" aria-hidden="true">
            CCB
          </span>
        </div>

        <div className="visita__texto">
          <p className="eyebrow reveal">Venha nos ver</p>
          <h2 id="visita-titulo" className="reveal" style={{ '--reveal-delay': '80ms' }}>
            Além da loja, temos as <em className="accent">barracas</em> nos dias de culto.
          </h2>
          <p className="lead reveal" style={{ '--reveal-delay': '150ms' }}>
            Nos dias de culto, você também nos encontra nas barracas da CCB, com os mesmos
            artigos da loja: véus, broches, bolsas, gravatas e acessórios escolhidos com cuidado.
          </p>

          <div className="visita__horarios reveal" style={{ '--reveal-delay': '220ms' }}>
            <h3 className="visita__horarios-titulo">Dias e horários de culto</h3>
            <ul className="visita__lista">
              {CULTOS.map((culto) => (
                <li key={culto.dia} className="visita__culto">
                  <span className="visita__culto-dia">{culto.dia}</span>
                  <span className="visita__culto-horario">{culto.horario}</span>
                </li>
              ))}
            </ul>
            <p className="visita__nota">
              As barracas atendem antes e depois de cada culto. Os horários podem variar
              conforme a congregação — confirme com a sua casa de oração.
            </p>
          </div>

          <div className="visita__acao reveal" style={{ '--reveal-delay': '300ms' }}>
            <Button to="/#contato">Falar com a loja</Button>
          </div>
        </div>
      </div>
    </section>
  );
}
