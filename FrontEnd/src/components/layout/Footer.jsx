import { Link } from 'react-router-dom';
import Logo from '../ui/Logo.jsx';
import SocialLinks from '../ui/SocialLinks.jsx';
import { loja } from '../../config/loja.js';
import { onlyDigits } from '../../utils/masks.js';
import './Footer.css';

function ItemContato({ rotulo, children }) {
  return (
    <li className="footer__contato-item">
      <span className="footer__contato-rotulo">{rotulo}</span>
      <span className="footer__contato-valor">{children}</span>
    </li>
  );
}

export default function Footer() {
  const telefoneDigitos = onlyDigits(loja.telefone);
  const whatsappDigitos = onlyDigits(loja.whatsapp);

  return (
    <footer className="footer">
      <div className="container footer__topo">
        <div className="footer__marca">
          <Link to="/" aria-label="Divine Music — ir para a página inicial">
            <Logo variant="light" className="footer__logo" />
          </Link>
          <p className="footer__descricao">
            Artigos religiosos escolhidos com cuidado para acompanhar a comunidade nos cultos
            e no dia a dia, desde {loja.fundacao}.
          </p>
          <SocialLinks className="footer__social" />
        </div>

        <nav className="footer__coluna" aria-labelledby="rodape-navegacao">
          <h2 id="rodape-navegacao" className="footer__titulo">
            Navegação
          </h2>
          <ul className="footer__links">
            <li>
              <Link to="/">Início</Link>
            </li>
            <li>
              <Link to="/#sobre">A loja</Link>
            </li>
            <li>
              <Link to="/#origem">Nossa origem</Link>
            </li>
            <li>
              <Link to="/#visita">Venha nos ver</Link>
            </li>
            <li>
              <Link to="/#contato">Contato</Link>
            </li>
            <li>
              <Link to="/login">Entrar</Link>
            </li>
            <li>
              <Link to="/cadastro">Criar conta</Link>
            </li>
          </ul>
        </nav>

        <div className="footer__coluna footer__coluna--contato">
          <h2 className="footer__titulo">Atendimento</h2>
          <ul className="footer__contatos">
            {loja.endereco && <ItemContato rotulo="Endereço">{loja.endereco}</ItemContato>}
            {loja.telefone && (
              <ItemContato rotulo="Telefone">
                <a href={`tel:${telefoneDigitos}`}>{loja.telefone}</a>
              </ItemContato>
            )}
            {loja.whatsapp && (
              <ItemContato rotulo="WhatsApp">
                <a
                  href={`https://wa.me/${whatsappDigitos}`}
                  target="_blank"
                  rel="noopener noreferrer"
                >
                  {loja.telefone || 'Conversar no WhatsApp'}
                </a>
              </ItemContato>
            )}
            {loja.email && (
              <ItemContato rotulo="E-mail">
                <a href={`mailto:${loja.email}`}>{loja.email}</a>
              </ItemContato>
            )}
          </ul>
        </div>

        <div className="footer__coluna">
          <h2 className="footer__titulo">Horário</h2>
          <p className="footer__horario">
            {loja.horario || 'Consulte nossos horários de atendimento pelos canais de contato.'}
          </p>
          <p className="footer__nota">
            Atendimento presencial e pessoal, com o cuidado que a sua visita merece.
          </p>
          <Link className="footer__cta" to="/cadastro">
            Fazer cadastro
          </Link>
        </div>
      </div>

      <div className="footer__rodape">
        <div className="container footer__rodape-inner">
          <p>
            © {new Date().getFullYear()} {loja.nome}. Todos os direitos reservados.
          </p>
          <p className="footer__assinatura">Site institucional · Artigos religiosos</p>
        </div>
      </div>
    </footer>
  );
}
