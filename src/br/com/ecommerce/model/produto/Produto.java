package br.com.ecommerce.model.produto;

import br.com.ecommerce.model.Endereco;

public abstract class Produto {
    protected String id;
    protected String nome;
    protected String descricao;
    protected double precoBase;
    protected int estoque;
    protected boolean ativo;

    Produto(String id, String nome, String descricao, double precoBase, int estoque){
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.precoBase = precoBase;
        this.estoque = estoque;
    }

    public abstract double calcularFrete(Endereco endereco);

    public abstract boolean isEntregaImediata();

    //Getters e Setters

    public String getId(){
        return id;
    }

    public void setId(String id){
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public void setPrecoBase(double precoBase) {
        this.precoBase = precoBase;
    }

    public int getEstoque() {
        return estoque;
    }

    public void setEstoque(int qtd) {
        this.estoque = qtd;
    }

    public boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(boolean isAtivo) {
        this.ativo = isAtivo;
    }
}
