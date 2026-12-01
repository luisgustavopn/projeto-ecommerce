package br.com.ecommerce.model.produto;

import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.util.ObjetoSerializavel;

import java.util.UUID;

public class ProdutoDigital extends Produto implements ObjetoSerializavel {
    private String urlDownload;
    private double tamanhoMb;
    private String chaveLicenca;

    public ProdutoDigital(String id, String nome, String descricao, double precoBase, String urlDownload, double tamanhoMb){
        super(id, nome, descricao, precoBase, 0);
        this.urlDownload = urlDownload;
        this.tamanhoMb = tamanhoMb;
        this.chaveLicenca = gerarChaveAcesso();
    }

    public String gerarChaveAcesso(){
        UUID randomId = UUID.randomUUID();
        return randomId.toString();
    }

    public double calcularFrete(Endereco destino){
        return 0;
    }

    public boolean isEntregaImediata() {
        return true;
    }

    @Override
    public String formatarLinhaArquivo() {
        return id + ";" + nome + ";" + descricao + ";" + precoBase + ";" + "N/A" + ";" + urlDownload + ";" + tamanhoMb + ";" + chaveLicenca + ";" + getAtivo();
    }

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
