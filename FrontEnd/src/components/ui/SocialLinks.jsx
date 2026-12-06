import { loja } from '../../config/loja.js';
import { onlyDigits } from '../../utils/masks.js';
import './SocialLinks.css';

function Icone({ children }) {
  return (
    <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true" focusable="false">
      {children}
    </svg>
  );
}

const ICONES = {
  instagram: (
    <Icone>
      <rect x="3" y="3" width="18" height="18" rx="5" fill="none" stroke="currentColor" strokeWidth="1.7" />
      <circle cx="12" cy="12" r="4" fill="none" stroke="currentColor" strokeWidth="1.7" />
      <circle cx="17.2" cy="6.8" r="1.1" fill="currentColor" />
    </Icone>
  ),
  facebook: (
    <Icone>
      <path
        d="M14.5 8.5H17V5h-2.5C11.9 5 10 6.9 10 9.5V12H7v3.5h3V21h3.5v-5.5H16l.5-3.5h-3V9.5c0-.6.4-1 1-1Z"
        fill="currentColor"
      />
    </Icone>
  ),
  whatsapp: (
    <Icone>
      <path
        d="M12.04 2.5a9.4 9.4 0 0 0-8.1 14.15L2.5 21.5l4.98-1.4A9.4 9.4 0 1 0 12.04 2.5Zm0 1.8a7.6 7.6 0 0 1 6.47 11.6l-.28.45.52 1.9-1.96-.55-.44.26a7.6 7.6 0 1 1-4.31-13.66Zm-2.7 3.6c-.2 0-.52.08-.8.38-.27.3-1.04 1.02-1.04 2.48 0 1.47 1.06 2.88 1.2 3.08.16.2 2.08 3.32 5.16 4.52 2.56 1 3.09.8 3.64.75.56-.05 1.8-.73 2.05-1.44.25-.7.25-1.31.18-1.44-.08-.12-.28-.2-.58-.35-.3-.15-1.78-.88-2.05-.98-.28-.1-.48-.15-.68.15-.2.3-.78.98-.95 1.18-.18.2-.35.22-.65.08-.3-.15-1.27-.47-2.42-1.5-.9-.8-1.5-1.78-1.68-2.08-.17-.3-.02-.46.13-.61.14-.13.3-.35.45-.52.15-.18.2-.3.3-.5.1-.2.05-.38-.02-.53-.08-.15-.68-1.63-.93-2.23-.24-.58-.49-.5-.68-.51h-.56Z"
        fill="currentColor"
      />
    </Icone>
  ),
};

export default function SocialLinks({ className = '', labels = false }) {
  const redes = [
    { chave: 'instagram', rotulo: 'Instagram', href: loja.instagram },
    { chave: 'facebook', rotulo: 'Facebook', href: loja.facebook },
    {
      chave: 'whatsapp',
      rotulo: 'WhatsApp',
      href: loja.whatsapp ? `https://wa.me/${onlyDigits(loja.whatsapp)}` : '',
    },
  ].filter((rede) => rede.href);

  if (redes.length === 0) return null;

  return (
    <ul className={`socials ${className}`.trim()}>
      {redes.map((rede) => (
        <li key={rede.chave}>
          <a
            className="socials__link"
            href={rede.href}
            target="_blank"
            rel="noopener noreferrer"
            aria-label={`${rede.rotulo} da Divine Music (abre em nova aba)`}
          >
            {ICONES[rede.chave]}
            {labels && <span>{rede.rotulo}</span>}
          </a>
        </li>
      ))}
    </ul>
  );
}
