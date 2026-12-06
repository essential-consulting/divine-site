// Padroniza qualquer falha HTTP em um ApiError com mensagem pronta para exibir.
// O back-end responde erros sem corpo (apenas o status), então a mensagem vem do status.

export class ApiError extends Error {
  constructor({ status = 0, code = 'HTTP', message }) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
  }
}

const MENSAGENS = {
  400: 'Os dados enviados não foram aceitos. Confira as informações e tente novamente.',
  401: 'Sua sessão expirou ou você não está autenticado. Entre novamente.',
  403: 'Você não tem permissão para realizar esta ação.',
  404: 'O item procurado não foi encontrado.',
  409: 'Esta informação já está cadastrada.',
};

function mensagemPorStatus(status) {
  if (MENSAGENS[status]) return MENSAGENS[status];
  if (status >= 500) return 'O servidor encontrou um problema. Tente novamente em alguns instantes.';
  return 'Não foi possível concluir a solicitação. Tente novamente.';
}

export function normalizeError(error) {
  if (error instanceof ApiError) return error;

  if (error?.response) {
    const { status } = error.response;
    return new ApiError({ status, message: mensagemPorStatus(status) });
  }
  if (error?.code === 'ECONNABORTED') {
    return new ApiError({
      code: 'TIMEOUT',
      message: 'O servidor demorou para responder. Tente novamente em instantes.',
    });
  }
  return new ApiError({
    code: 'NETWORK',
    message: 'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.',
  });
}

// Troca a mensagem de acordo com o status quando a tela sabe o contexto (ex.: login).
export function withMessage(error, porStatus) {
  const err = normalizeError(error);
  if (porStatus[err.status]) err.message = porStatus[err.status];
  return err;
}
