import { useCallback, useEffect, useRef, useState } from 'react';

// Controla os estados de uma chamada à API: carregando, sucesso e erro.
// execute() nunca lança: devolve { ok, data } ou { ok: false, error }.
export function useRequest(requestFn) {
  const [state, setState] = useState({ status: 'idle', data: null, error: null });
  const fnRef = useRef(requestFn);
  const mounted = useRef(true);
  fnRef.current = requestFn;

  useEffect(() => {
    mounted.current = true;
    return () => {
      mounted.current = false;
    };
  }, []);

  const execute = useCallback(async (...args) => {
    setState({ status: 'loading', data: null, error: null });
    try {
      const data = await fnRef.current(...args);
      if (mounted.current) setState({ status: 'success', data, error: null });
      return { ok: true, data };
    } catch (error) {
      if (mounted.current) setState({ status: 'error', data: null, error });
      return { ok: false, error };
    }
  }, []);

  const reset = useCallback(() => setState({ status: 'idle', data: null, error: null }), []);

  return {
    execute,
    reset,
    data: state.data,
    error: state.error,
    loading: state.status === 'loading',
    isSuccess: state.status === 'success',
    isError: state.status === 'error',
  };
}
