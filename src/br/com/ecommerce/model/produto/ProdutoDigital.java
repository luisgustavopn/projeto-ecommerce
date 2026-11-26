package br.com.ecommerce.model.produto;

import br.com.ecommerce.model.Endereco;

public class ProdutoDigital extends Produto {
    private String urlDownload;
    private double tamanhoMb;
    private String chaveLicenca;

    ProdutoDigital(String id, String nome, String descricao, double precoBase, int estoque, String urlDownload, double tamanhoMb){
        super(id, nome, descricao, precoBase, estoque);
        this.urlDownload = urlDownload;
        this.tamanhoMb = tamanhoMb;
    }

    public double calcularFrete(Endereco destino){
        return 0;
    };

    public boolean isEntregaImediata() {
        return true;
    };

    //Getters e Setters

    public String getUrlDownload() {
        return urlDownload;
    }

    public void setUrlDownload(String urlDownload) {
        this.urlDownload = urlDownload;
    }

    public double getTamanhoMb() {
        return tamanhoMb;
    }

    public void setTamanhoMb(double tamanhoMb) {
        this.tamanhoMb = tamanhoMb;
    }

    public String getChaveLicenca() {
        return chaveLicenca;
    }

    public void setChaveLicenca(String chaveLicenca) {
        this.chaveLicenca = chaveLicenca;
    }
}
