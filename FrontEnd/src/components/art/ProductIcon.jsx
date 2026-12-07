import './ProductIcon.css';

const FORMAS = {
  veu: (
    <>
      <path d="M15 8 H33 L42 36 Q37.5 43 33 36 Q28.5 43 24 36 Q19.5 43 15 36 Q10.5 43 6 36 Z" />
      <circle cx="24" cy="15" r="2.5" />
    </>
  ),
  bolsa: (
    <>
      <rect x="7" y="17" width="34" height="22" rx="3" />
      <path d="M17 17 V12 a3 3 0 0 1 3 -3 h8 a3 3 0 0 1 3 3 V17" />
      <path d="M7 27 H41" />
      <rect x="21" y="24" width="6" height="6" rx="1" />
    </>
  ),
  gravata: (
    <>
      <path d="M20 6 H28 L30 13 H18 Z" />
      <path d="M18 13 H30 L34 37 L24 44 L14 37 Z" />
    </>
  ),
  biblia: (
    <>
      <path d="M12 6 H34 a4 4 0 0 1 4 4 V42 H16 a4 4 0 0 1 -4 -4 Z" />
      <path d="M25 15 V29 M19 21 H31" />
    </>
  ),
  musica: (
    <>
      <circle cx="24" cy="24" r="17" />
      <circle cx="24" cy="24" r="4" />
      <path d="M33 14 a13 13 0 0 1 4 6" />
    </>
  ),
  acessorio: (
    <>
      <circle cx="24" cy="19" r="11" />
      <circle cx="24" cy="19" r="4" />
      <path d="M17 29 L13 44 L24 39 L35 44 L31 29" />
    </>
  ),
};

export default function ProductIcon({ name }) {
  return (
    <svg className="product-icon" viewBox="0 0 48 48" aria-hidden="true" focusable="false">
      {FORMAS[name]}
    </svg>
  );
}
