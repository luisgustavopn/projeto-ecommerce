package br.com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;

import br.com.ecommerce.model.Avaliacao;
import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.util.PersistenciaUtil;

public class AvaliacaoService {

    private static final String ARQUIVO_AVALIACOES = "avaliacoes.txt";
    private List<Avaliacao> avaliacoes;
    private PersistenciaUtil persistencia;

    public AvaliacaoService() {
        this.persistencia = new PersistenciaUtil();
        this.avaliacoes = new ArrayList<>();
    }

    public Avaliacao cadastrarAvaliacao(int nota, String comentario, Usuario autor, Produto produto) {
        Long id = (long) (avaliacoes.size() + 1);
        Avaliacao avaliacao = new Avaliacao(id, nota, comentario, autor, produto);
        avaliacoes.add(avaliacao);
        persistencia.salvarObjeto(avaliacao, ARQUIVO_AVALIACOES);
        return avaliacao;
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
