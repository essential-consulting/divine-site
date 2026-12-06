import { createContext, useCallback, useEffect, useMemo, useState } from 'react';
import * as usuariosService from '../services/usuariosService.js';
import {
  AUTH_EXPIRED_EVENT,
  clearSession,
  readAmbiente,
  readSession,
  saveAmbiente,
  saveSession,
} from '../services/tokenStorage.js';

export const AuthContext = createContext(null);

function ambienteInicial(tipoAcesso) {
  if (tipoAcesso === 'LOJA') return { tipo: 'loja' };
  if (tipoAcesso === 'BARRACA') return { tipo: 'barraca' };
  return null;
}

export function AuthProvider({ children }) {
  const [sessao, setSessao] = useState(() => readSession());
  const [ambiente, setAmbiente] = useState(() => readAmbiente());

  const login = useCallback(async (credenciais) => {
    const data = await usuariosService.login(credenciais);
    const nova = {
      token: data.token,
      user: {
        id: data.userId,
        nome: data.nome,
        email: data.email,
        tipoUsuario: data.tipoUsuario,
        tipoAcesso: data.tipoAcesso || 'AMBOS',
        cargo: data.cargo,
      },
    };
    saveSession(nova);
    setSessao(nova);

    const ambienteDoUsuario = ambienteInicial(nova.user.tipoAcesso);
    saveAmbiente(ambienteDoUsuario);
    setAmbiente(ambienteDoUsuario);

    return nova;
  }, []);

  const logout = useCallback(() => {
    clearSession();
    setSessao(null);
    setAmbiente(null);
  }, []);

  const escolherAmbiente = useCallback((novoAmbiente) => {
    saveAmbiente(novoAmbiente);
    setAmbiente(novoAmbiente);
  }, []);

  // O interceptor do Axios avisa quando o token deixa de valer.
  useEffect(() => {
    window.addEventListener(AUTH_EXPIRED_EVENT, logout);
    return () => window.removeEventListener(AUTH_EXPIRED_EVENT, logout);
  }, [logout]);

  const value = useMemo(
    () => ({
      user: sessao?.user ?? null,
      token: sessao?.token ?? null,
      isAuthenticated: Boolean(sessao?.token),
      ambiente,
      escolherAmbiente,
      login,
      logout,
    }),
    [sessao, ambiente, escolherAmbiente, login, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
