import api from './api.js';
import { withMessage } from '../utils/httpError.js';

// Contratos conforme VendaController / DTOs do back-end.

/** Converte vendas com vários itens do back-end em linhas para o painel. */
export async function listar() {
  const { data } = await api.get('/vendas');
  return data.flatMap((venda) =>
    (venda.itens || []).map((item) => ({
      id: `${venda.id}-${item.idProduto}`,
      vendaId: venda.id,
      produtoId: item.idProduto,
      produtoNome: item.nomeProduto,
      categoria: item.categoria,
      quantidade: item.quantidade,
      valorTotal: item.subtotal,
      dataVenda: venda.vendidoEm,
      local: venda.localEstoque === 'LOJA' ? 'Loja' : venda.localEstoque,
      responsavel: venda.vendedor,
    })),
  );
}

/** POST /vendas → 201. Dá baixa no estoque normalizado por local. */
export async function cadastrar({ produtoId, quantidade, local }) {
  try {
    const { data } = await api.post('/vendas', {
      tipoLocalEstoque: local === 'Loja' ? 'LOJA' : 'BARRACA',
      formaPagamento: 'PIX',
      desconto: 0,
      itens: [{ fkProduto: produtoId, quantidade }],
    });
    return data;
  } catch (error) {
    throw withMessage(error, {
      404: 'Produto não encontrado. Atualize a página e tente novamente.',
      409: 'Estoque insuficiente para esta quantidade. Confira o saldo e tente novamente.',
    });
  }
}
