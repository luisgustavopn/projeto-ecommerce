package br.com.ecommerce.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.model.pedido.ItemPedido;
import br.com.ecommerce.model.pedido.Pedido;
import br.com.ecommerce.model.pedido.StatusPedido;
import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.util.ObjetoSerializavel;
import br.com.ecommerce.util.PersistenciaUtil;

public class PedidoService {

    private static final String ARQUIVO_PEDIDOS = "pedidos.txt";
    private List<Pedido> pedidos;
    private PersistenciaUtil persistencia;
    private UsuarioService usuarioService;
    private ItemPedidoService itemPedidoService;

    public PedidoService(UsuarioService usuarioService, ItemPedidoService itemPedidoService) {
        this.persistencia = new PersistenciaUtil();
        this.pedidos = new ArrayList<>();
        this.usuarioService = usuarioService;
        this.itemPedidoService = itemPedidoService;
        carregarPedidos();
    }

    public Pedido criarPedido(Usuario usuario, Endereco entrega, List<ItemPedido> itens) {
        String id = gerarNovoId();
        Pedido pedido = new Pedido(id, usuario, entrega, itens);
        salvarPedido(pedido);
        return pedido;
    }

    public String gerarNovoId() {
        return "PED-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    public void salvarPedido(Pedido pedido) {
        pedidos.add(pedido);
        persistencia.salvarObjeto(pedido, ARQUIVO_PEDIDOS);
    }

    public void carregarPedidos() {
        pedidos.clear();
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_PEDIDOS);

        for (String linha : linhas) {
            String[] partes = linha.split(";");
            if (partes.length < 10) {
                continue;
            }

            String id = partes[0];
            LocalDateTime dataCriacao = LocalDateTime.parse(partes[1]);
            Usuario usuario = buscarUsuarioPorId(partes[2]);
            double valorFrete = Double.parseDouble(partes[5]);
            double valorDesconto = Double.parseDouble(partes[6]);
            double valorTotal = Double.parseDouble(partes[7]);
            StatusPedido status = StatusPedido.valueOf(partes[8]);

            List<ItemPedido> itensDoPedido = new ArrayList<>();
            String[] idsItens = partes[9].split(",");
            for (String idItem : idsItens) {
                ItemPedido item = itemPedidoService.buscarItemPedidoPeloId(idItem.trim());
                if (item != null) {
                    itensDoPedido.add(item);
                }
            }

            if (usuario != null && !itensDoPedido.isEmpty()) {
                pedidos.add(new Pedido(id, dataCriacao, usuario, null, itensDoPedido,
                        valorFrete, valorDesconto, valorTotal, status));
            }
        }
    }

    private Usuario buscarUsuarioPorId(String idUsuario) {
        for (Usuario u : usuarioService.getUsuarios()) {
            if (u.getId().equals(idUsuario)) {
                return u;
            }
        }
        return null;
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

        atualizarPedidoNoArquivo(pedido);
    }

    public void cancelarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo.");
        }
        pedido.cancelarPedido();
        atualizarPedidoNoArquivo(pedido);
    }

    public void autorizarEstorno(Usuario admin, Pedido pedido) {
        if (admin == null) {
            throw new IllegalArgumentException("Usuário administrador não pode ser nulo.");
        }
        admin.autorizarEstorno(pedido);
        atualizarPedidoNoArquivo(pedido);
    }

    public void atualizarPedidoNoArquivo(Pedido pedido) {
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_PEDIDOS);
        for (String linha : linhas) {
            if (linha.startsWith(pedido.getId() + ";")) {
                ObjetoSerializavel antigo = () -> linha;
                persistencia.editarObjeto(antigo, pedido, ARQUIVO_PEDIDOS);
                return;
            }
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
