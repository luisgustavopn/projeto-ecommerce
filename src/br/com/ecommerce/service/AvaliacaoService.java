package br.com.ecommerce.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.ecommerce.model.Avaliacao;
import br.com.ecommerce.model.pedido.ItemPedido;
import br.com.ecommerce.model.pedido.Pedido;
import br.com.ecommerce.model.pedido.StatusPedido;
import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.util.PersistenciaUtil;

public class AvaliacaoService {

    private static final String ARQUIVO_AVALIACOES = "avaliacoes.txt";
    private List<Avaliacao> avaliacoes;
    private PersistenciaUtil persistencia;
    private PedidoService pedidoService;
    private UsuarioService usuarioService;
    private ProdutoService produtoService;

    public AvaliacaoService() {
        this.persistencia = new PersistenciaUtil();
        this.avaliacoes = new ArrayList<>();
        this.pedidoService = new PedidoService();
        this.usuarioService = new UsuarioService();
        this.produtoService = new ProdutoService();
        carregarAvaliacoes();
    }

    public AvaliacaoService(PedidoService pedidoService, UsuarioService usuarioService) {
        this.persistencia = new PersistenciaUtil();
        this.avaliacoes = new ArrayList<>();
        this.pedidoService = pedidoService;
        this.usuarioService = usuarioService;
        this.produtoService = new ProdutoService();
        carregarAvaliacoes();
    }

    public Avaliacao cadastrarAvaliacao(int nota, String comentario, Usuario autor, Produto produto) {
        if (!usuarioRecebeuProduto(autor, produto)) {
            throw new IllegalStateException("Avaliação negada: você precisa ter um pedido ENTREGUE contendo este produto.");
        }

        Long id = (long) (avaliacoes.size() + 1);
        Avaliacao avaliacao = new Avaliacao(id, nota, comentario, autor, produto);
        avaliacoes.add(avaliacao);
        persistencia.salvarObjeto(avaliacao, ARQUIVO_AVALIACOES);
        return avaliacao;
    }

    private boolean usuarioRecebeuProduto(Usuario autor, Produto produto) {
        if (pedidoService == null || autor == null || produto == null) {
            return false;
        }

        List<Pedido> pedidosDoUsuario = pedidoService.listarPorUsuario(autor.getId());
        for (Pedido pedido : pedidosDoUsuario) {
            if (pedido.getStatus() == StatusPedido.ENTREGUE) {
                for (ItemPedido item : pedido.getItens()) {
                    if (item.getProduto().getId().equals(produto.getId())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void carregarAvaliacoes() {
        avaliacoes.clear();
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_AVALIACOES);
        for (String linha : linhas) {
            String[] partes = linha.split(";");
            if (partes.length < 6) {
                continue;
            }

            Long id = Long.parseLong(partes[0]);
            int nota = Integer.parseInt(partes[1]);
            String comentario = partes[2];
            LocalDate data = LocalDate.parse(partes[3]);
            Usuario autor = buscarUsuarioPorId(partes[4]);
            Produto produto = produtoService.buscarProdutoPeloId(partes[5]);

            if (autor != null && produto != null) {
                Avaliacao avaliacao = new Avaliacao(id, nota, comentario, autor, produto);
                avaliacao.setDataAvaliacao(data);
                avaliacoes.add(avaliacao);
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

    public List<Avaliacao> listarPorProduto(String produtoId) {
        List<Avaliacao> resultado = new ArrayList<>();
        for (Avaliacao a : avaliacoes) {
            if (a.getProduto().getId().equals(produtoId)) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    public List<Avaliacao> listarPorUsuario(String usuarioId) {
        List<Avaliacao> resultado = new ArrayList<>();
        for (Avaliacao a : avaliacoes) {
            if (a.getAutor().getId().equals(usuarioId)) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    public double calcularMediaProduto(String produtoId) {
        List<Avaliacao> lista = listarPorProduto(produtoId);
        if (lista.isEmpty()) {
            return 0;
        }
        double soma = 0;
        for (Avaliacao a : lista) {
            soma += a.getNota();
        }
        return soma / lista.size();
    }

    public List<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }
}