package br.com.ecommerce.service;

import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.produto.ProdutoDigital;
import br.com.ecommerce.util.ObjetoSerializavel;
import br.com.ecommerce.util.PersistenciaUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProdutoDigitalService {

    private static final String ARQUIVO_PRODUTOS_DIGITAIS = "produtos_digitais.txt";
    private List<ProdutoDigital> produtosDigitais;
    private PersistenciaUtil persistencia;

    public ProdutoDigitalService() {
        this.persistencia = new PersistenciaUtil();
        this.produtosDigitais = new ArrayList<>();
    }

    public ProdutoDigital cadastrarProdutoDigital(String nome , String descricao,
                                                double precoBase, String urlDownLoad,
                                                double tamanhoMb
    ) {
        String id = "PROD-DIGITAL-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        ProdutoDigital novoProdDigital = new ProdutoDigital(id, nome, descricao, precoBase, urlDownLoad, tamanhoMb);
        novoProdDigital.gerarChaveAcesso();
        novoProdDigital.setAtivo(true);
        persistencia.salvarObjeto(novoProdDigital, ARQUIVO_PRODUTOS_DIGITAIS);
        return novoProdDigital;
    }

    public List<ProdutoDigital> carregarProdutosDigitais(){
        produtosDigitais.clear();
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_PRODUTOS_DIGITAIS);
        for (String linha : linhas) {
            String[] partes = linha.split(";");
            if (partes.length >= 8) {
                ProdutoDigital produtoDigital = new ProdutoDigital(
                        partes[0], partes[1], partes[2],
                        Double.parseDouble(partes[3]),
                        partes[5], Double.parseDouble(partes[6])
                );
                
                produtoDigital.setAtivo(Boolean.parseBoolean(partes[7]));
                produtosDigitais.add(produtoDigital);
            }
        }
        return produtosDigitais;
    }

    public void atualizarProdutoNoArquivo(ProdutoDigital produto) {
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_PRODUTOS_DIGITAIS);
        for (String linha : linhas) {
            if (linha.startsWith(produto.getId() + ";")) {
                ObjetoSerializavel antigo = () -> linha;
                ObjetoSerializavel atualizado = () -> produto.getId() + ";" + produto.getNome() + ";"
                        + produto.getDescricao() + ";" + produto.getPrecoBase() + ";"
                        + produto.getEstoque() + ";" + produto.getUrlDownload() + ";"
                        + produto.getTamanhoMb() + ";" + produto.getAtivo();
                persistencia.editarObjeto(antigo, atualizado, ARQUIVO_PRODUTOS_DIGITAIS);
                return;
            }
        }
    }

    public ProdutoDigital buscarProdutoDigitalPeloId(String idProduto){
        for(ProdutoDigital pd: produtosDigitais) {
            if(pd.getId().equals(idProduto)) {
                return pd;
            }
        }

        return null;
    }

    public void editarProdutoDigital(ProdutoDigital produtoDigitalEditado){
        ProdutoDigital produtoDigitalAntigo = buscarProdutoDigitalPeloId(produtoDigitalEditado.getId());
        int indice = produtosDigitais.indexOf(produtoDigitalAntigo);
        produtosDigitais.set(indice, produtoDigitalEditado);
        persistencia.editarObjeto(produtoDigitalAntigo, produtoDigitalEditado, ARQUIVO_PRODUTOS_DIGITAIS);
    }

    public void excluirProdutoDigital(String idProdutoDigital){
        ProdutoDigital produtoDigital = buscarProdutoDigitalPeloId(idProdutoDigital);
        produtosDigitais.remove(produtoDigital);
        persistencia.removerObjeto(produtoDigital, ARQUIVO_PRODUTOS_DIGITAIS);
    }
}
