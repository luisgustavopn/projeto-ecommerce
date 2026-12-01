package br.com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.ecommerce.model.produto.ProdutoFisico;
import br.com.ecommerce.util.ObjetoSerializavel;
import br.com.ecommerce.util.PersistenciaUtil;

public class ProdutoFisicoService{

    private static final String ARQUIVO_PRODUTOS_FISICOS = "produtos_fisicos.txt";
    private List<ProdutoFisico> produtosFisicos;
    private PersistenciaUtil persistencia;

    public ProdutoFisicoService() {
        this.persistencia = new PersistenciaUtil();
        this.produtosFisicos = new ArrayList<>();
    }

    public ProdutoFisico cadastrarProdutoFisico(String nome , String descricao,
        double precoBase, int estoque, double pesoKg,
        double alturaCm, double larguraCm , double profundidadeCm
    ) {
        String id = "PROD-FISICO-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        ProdutoFisico novoProdFisico = new ProdutoFisico(id, nome, descricao, precoBase, estoque, pesoKg, alturaCm, larguraCm, profundidadeCm);
        novoProdFisico.setAtivo(true);
        persistencia.salvarObjeto(novoProdFisico, ARQUIVO_PRODUTOS_FISICOS);
        return novoProdFisico;
    }

    public List<ProdutoFisico> carregarProdutosFisicos(){
        produtosFisicos.clear();
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_PRODUTOS_FISICOS);
        for (String linha : linhas) {
            String[] partes = linha.split(";");

            if (partes.length >= 9) {
                String id = partes[0];
                String nome = partes[1];
                String descricao = partes[2];
                double precoBase = Double.parseDouble(partes[3]);
                int estoque = Integer.parseInt(partes[4]);
                double pesoKg = Double.parseDouble(partes[5]);
                double alturaCm = Double.parseDouble(partes[6]);
                double larguraCm = Double.parseDouble(partes[7]);
                double profundidadeCm = Double.parseDouble(partes[8]);

                ProdutoFisico produtoFisico = new ProdutoFisico(
                        id, nome, descricao, precoBase, estoque, pesoKg,
                        alturaCm, larguraCm, profundidadeCm
                );
                
                produtoFisico.setAtivo(Boolean.parseBoolean(partes[9]));
                produtosFisicos.add(produtoFisico);
            }
        }
        return produtosFisicos;
    }

    public void atualizarProdutoNoArquivo(ProdutoFisico produto) {
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_PRODUTOS_FISICOS);
        for (String linha : linhas) {
            if (linha.startsWith(produto.getId() + ";")) {
                ObjetoSerializavel antigo = () -> linha;
                persistencia.editarObjeto(antigo, produto, ARQUIVO_PRODUTOS_FISICOS);
                return;
            }
        }
    }
}
