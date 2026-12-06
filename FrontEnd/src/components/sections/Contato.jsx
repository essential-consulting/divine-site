import Button from '../ui/Button.jsx';
import SocialLinks from '../ui/SocialLinks.jsx';
import { loja } from '../../config/loja.js';
import { onlyDigits } from '../../utils/masks.js';
import './Contato.css';

export default function Contato() {
  const canais = [
    loja.endereco && {
      rotulo: 'Endereço',
      valor: loja.endereco,
      nota: 'Venha nos visitar pessoalmente.',
    },
    loja.telefone && {
      rotulo: 'Telefone',
      valor: loja.telefone,
      href: `tel:${onlyDigits(loja.telefone)}`,
      nota: 'Atendimento por telefone.',
    },
    loja.whatsapp && {
      rotulo: 'WhatsApp',
      valor: loja.telefone || 'Conversar no WhatsApp',
      href: `https://wa.me/${onlyDigits(loja.whatsapp)}`,
      externo: true,
      nota: 'Mande uma mensagem quando quiser.',
    },
    loja.email && {
      rotulo: 'E-mail',
      valor: loja.email,
      href: `mailto:${loja.email}`,
      nota: 'Escreva com calma, respondemos.',
    },
    loja.horario && {
      rotulo: 'Horário',
      valor: loja.horario,
      nota: 'Planeje a sua visita.',
      largo: true,
    },
  ].filter(Boolean);

  return (
    <section id="contato" tabIndex={-1} className="contato" aria-labelledby="contato-titulo">
      <div className="container">
        <div className="contato__topo">
          <div>
            <p className="eyebrow reveal">Contato</p>
            <h2 id="contato-titulo" className="reveal" style={{ '--reveal-delay': '80ms' }}>
              Vamos <em>conversar</em>?
            </h2>
          </div>
          <p className="contato__apoio reveal" style={{ '--reveal-delay': '160ms' }}>
            Estamos por perto para ajudar você a encontrar o que procura, tirar dúvidas ou
            simplesmente receber uma visita. Será um prazer atender.
          </p>
        </div>

        {canais.length > 0 ? (
          <ul className="contato__grid">
            {canais.map((canal, indice) => (
              <li
                key={canal.rotulo}
                className={`contato__card reveal${canal.largo ? ' contato__card--largo' : ''}`}
                style={{ '--reveal-delay': `${indice * 70}ms` }}
              >
                <span className="contato__numero" aria-hidden="true">
                  {String(indice + 1).padStart(2, '0')}
                </span>
                <span className="contato__rotulo">{canal.rotulo}</span>
                <p className="contato__valor">
                  {canal.href ? (
                    <a
                      href={canal.href}
                      {...(canal.externo
                        ? { target: '_blank', rel: 'noopener noreferrer' }
                        : {})}
                    >
                      {canal.valor}
                    </a>
                  ) : (
                    canal.valor
                  )}
                </p>
                <span className="contato__nota">{canal.nota}</span>
              </li>
            ))}
          </ul>
        ) : (
          <p className="contato__vazio">
            Em breve, nossos dados de contato estarão disponíveis aqui.
          </p>
        )}

        <div className="contato__rodape reveal" style={{ '--reveal-delay': '180ms' }}>
          <SocialLinks className="socials--labels" labels />
          <Button variant="secondary" to="/cadastro">
            Criar cadastro
          </Button>
        </div>
      </div>
    </section>
  );
}
