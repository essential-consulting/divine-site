// Guarda a sessão (token JWT + dados básicos do usuário) no navegador.
const KEY = 'divine-music:sessao';
const AMBIENTE_KEY = 'divine-music:ambiente';
export const AUTH_EXPIRED_EVENT = 'divine-music:auth-expired';

function tokenExpirado(token) {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const { exp } = JSON.parse(atob(base64));
    return exp ? exp * 1000 <= Date.now() : false;
  } catch {
    return false;
  }
}

export function readSession() {
  try {
    const raw = localStorage.getItem(KEY);
    const sessao = raw ? JSON.parse(raw) : null;
    if (!sessao?.token || tokenExpirado(sessao.token)) {
      if (raw) localStorage.removeItem(KEY);
      return null;
    }
    return sessao;
  } catch {
    return null;
  }
}

export function saveSession(sessao) {
  localStorage.setItem(KEY, JSON.stringify(sessao));
}

export function clearSession() {
  try {
    localStorage.removeItem(KEY);
    localStorage.removeItem(AMBIENTE_KEY);
  } catch {
    /* sem acesso ao armazenamento: nada a limpar */
  }
}

export function getToken() {
  return readSession()?.token ?? null;
}

// Ambiente escolhido: { tipo: 'loja' } ou { tipo: 'barraca', barracaId, barracaNome }.
export function readAmbiente() {
  try {
    const raw = localStorage.getItem(AMBIENTE_KEY);
    if (!raw) return null;
    const ambiente = JSON.parse(raw);
    if (ambiente?.tipo !== 'loja' && ambiente?.tipo !== 'barraca') return null;
    return ambiente;
  } catch {
    return null;
  }
}

export function saveAmbiente(ambiente) {
  try {
    if (!ambiente) localStorage.removeItem(AMBIENTE_KEY);
    else localStorage.setItem(AMBIENTE_KEY, JSON.stringify(ambiente));
  } catch {
    /* sem acesso ao armazenamento: a escolha vale só para esta aba */
  }
}
