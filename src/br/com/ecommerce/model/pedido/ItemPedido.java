package br.com.ecommerce.model.pedido;

import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.util.ObjetoSerializavel;

public class ItemPedido implements ObjetoSerializavel {

	private String id;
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
    
    public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public void setProduto(Produto produto) {
		this.produto = produto;
	}

	public void setPreco(double preco) {
		this.preco = preco;
	}

	@Override
    public String toString() {
        return "Id do Item: " + id + " - " + produto.getNome() + " (x" + quantidade + ") - R$ " + calcularSubtotal();
    }

	@Override
	public String formatarLinhaArquivo() {
		return id + ";" + produto.getId() + ";" + quantidade + ";" + preco;
	}
}
