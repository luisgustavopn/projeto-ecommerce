package br.com.ecommerce.model.pedido;

import br.com.ecommerce.model.produto.Produto;

public class ItemPedido {

    private Produto produto;
    private int quantidade;
    private double preco;

    public ItemPedido(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        this.produto = produto;
        this.quantidade = quantidade;
        this.preco = produto.getPrecoBase();
    }

    public double calcularSubtotal() {
        return preco * quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        this.quantidade = quantidade;
    }

    public double getPreco() {
        return preco;
    }

    @Override
    public String toString() {
        return produto.getNome() + " (x" + quantidade + ") - R$ " + calcularSubtotal();
    }
}
