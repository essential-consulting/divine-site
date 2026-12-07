import logoEscuro from '../../assets/logo-divine-music.png';
import logoClaro from '../../assets/logo-divine-music-light.png';

// A logo original tem fundo transparente; a versão clara mantém o amarelo,
// troca o preto por branco e recebe um contorno preto fino para separar
// as formas quando aparece sobre os fundos escuros do site.
export default function Logo({ variant = 'dark', className = '' }) {
  return (
    <img
      className={`logo ${className}`.trim()}
      src={variant === 'light' ? logoClaro : logoEscuro}
      alt="Divine Music"
      width="1000"
      height="329"
      decoding="async"
    />
  );
}
