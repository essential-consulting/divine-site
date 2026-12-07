export const onlyDigits = (value) => String(value ?? '').replace(/\D/g, '');

// (11) 91234-5678 — aceita até 11 dígitos (DDD + 9 dígitos).
export function maskPhone(value) {
  const d = onlyDigits(value).slice(0, 11);
  if (d.length === 0) return '';
  if (d.length <= 2) return `(${d}`;
  if (d.length <= 7) return `(${d.slice(0, 2)}) ${d.slice(2)}`;
  return `(${d.slice(0, 2)}) ${d.slice(2, 7)}-${d.slice(7)}`;
}

// Remove protocolo e barra final para exibir um perfil de forma limpa.
export function prettyUrl(url) {
  return String(url).replace(/^https?:\/\/(www\.)?/, '').replace(/\/$/, '');
}
