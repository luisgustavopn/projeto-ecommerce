package br.com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.model.pedido.ItemPedido;
import br.com.ecommerce.model.pedido.Pedido;
import br.com.ecommerce.model.pedido.StatusPedido;
import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.util.PersistenciaUtil;

public class PedidoService {

    private static final String ARQUIVO_PEDIDOS = "pedidos.txt";
    private List<Pedido> pedidos;
    private PersistenciaUtil persistencia;

    public PedidoService() {
        this.persistencia = new PersistenciaUtil();
        this.pedidos = new ArrayList<>();
    }

    public Pedido criarPedido(Usuario usuario, Endereco entrega, List<ItemPedido> itens) {
        String id = "PED-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        Pedido pedido = new Pedido(id, usuario, entrega, itens);
        pedidos.add(pedido);
        persistencia.salvarObjeto(pedido, ARQUIVO_PEDIDOS);
        return pedido;
    }

    public Pedido buscarPorId(String id) {
        for (Pedido p : pedidos) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    public List<Pedido> listarPorUsuario(String usuarioId) {
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido p : pedidos) {
            if (p.getUsuario().getId().equals(usuarioId)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public void avancarStatus(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo.");
        }

        StatusPedido status = pedido.getStatus();
        if (status == StatusPedido.PAGO) {
            if (pedido.isSomenteDigital()) {
                pedido.confirmarEntrega();
            } else {
                pedido.avancarParaSeparacao();
            }
        } else if (status == StatusPedido.EM_SEPARACAO) {
            pedido.despacharPedido();
        } else if (status == StatusPedido.ENVIADO) {
            pedido.confirmarEntrega();
        } else {
            throw new IllegalStateException("Não é possível avançar um pedido com status " + status);
        }
    }

    public List<String> listarProdutosMaisVendidos() {
        List<Produto> produtos = new ArrayList<>();
        List<Integer> quantidades = new ArrayList<>();

        for (Pedido p : pedidos) {
            if (p.getStatus() == StatusPedido.CANCELADO || p.getStatus() == StatusPedido.AGUARDANDO_PAGAMENTO) {
                continue;
            }
            for (ItemPedido item : p.getItens()) {
                Produto prod = item.getProduto();
                int idx = -1;
                for (int i = 0; i < produtos.size(); i++) {
                    if (produtos.get(i).getId().equals(prod.getId())) {
                        idx = i;
                        break;
                    }
                }
                if (idx == -1) {
                    produtos.add(prod);
                    quantidades.add(item.getQuantidade());
                } else {
                    quantidades.set(idx, quantidades.get(idx) + item.getQuantidade());
                }
            }
        }

        // Ordenação simples do mais vendido para o menos vendido
        for (int i = 0; i < quantidades.size(); i++) {
            for (int j = i + 1; j < quantidades.size(); j++) {
                if (quantidades.get(j) > quantidades.get(i)) {
                    int tempQtd = quantidades.get(i);
                    quantidades.set(i, quantidades.get(j));
                    quantidades.set(j, tempQtd);

                    Produto tempProd = produtos.get(i);
                    produtos.set(i, produtos.get(j));
                    produtos.set(j, tempProd);
                }
            }
        }

        List<String> ranking = new ArrayList<>();
        for (int i = 0; i < produtos.size(); i++) {
            ranking.add((i + 1) + "º - " + produtos.get(i).getNome() + " (" + quantidades.get(i) + " vendido(s))");
        }
        return ranking;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }
}
