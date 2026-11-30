package br.com.ecommerce.model.pedido;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.com.ecommerce.exception.EstoqueInsuficienteException;
import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.util.ObjetoSerializavel;

public class Carrinho implements ObjetoSerializavel{

	private String id;
    private LocalDateTime ultimaAtualizacao;
    private List<ItemPedido> itens;

    public Carrinho() {
        this.itens = new ArrayList<>();
        this.ultimaAtualizacao = LocalDateTime.now();
    }

    public void adicionarItem(Produto p, int qtd) {
        if (p == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (qtd <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        if (!p.getAtivo()) {
            throw new IllegalArgumentException("O produto " + p.getNome() + " está inativo.");
        }

        for (ItemPedido item : itens) {
            if (item.getProduto().getId().equals(p.getId())) {
                int novaQtd = item.getQuantidade() + qtd;
                if (p.getEstoque() < novaQtd) {
                    throw new EstoqueInsuficienteException("Estoque insuficiente para o produto " + p.getNome());
                }
                item.setQuantidade(novaQtd);
                this.ultimaAtualizacao = LocalDateTime.now();
                return;
            }
        }

        if (p.getEstoque() < qtd) {
            throw new EstoqueInsuficienteException("Estoque insuficiente para o produto " + p.getNome());
        }

        itens.add(new ItemPedido(p, qtd));
        this.ultimaAtualizacao = LocalDateTime.now();
    }

    public void removerItem(String produtoId) {
        if (produtoId == null || produtoId.isEmpty()) {
            throw new IllegalArgumentException("ID do produto inválido.");
        }

        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getProduto().getId().equals(produtoId)) {
                itens.remove(i);
                this.ultimaAtualizacao = LocalDateTime.now();
                return;
            }
        }

        throw new IllegalArgumentException("Produto não encontrado no carrinho.");
    }

    public double calcularSubtotal() {
        double subtotal = 0;
        for (ItemPedido item : itens) {
            subtotal += item.calcularSubtotal();
        }
        return subtotal;
    }

    public void limpar() {
        itens.clear();
        this.ultimaAtualizacao = LocalDateTime.now();
    }
    

	@Override
	public String formatarLinhaArquivo() {
		
		List<String> idsItens = new ArrayList<String>();
		
		for(ItemPedido i: itens) {
			idsItens.add(i.getId());
		}
		
		String itensPedido = (itens.size() > 0 && itens != null) ? String.join(",", idsItens) : "N/A";
		
		return id + ";" + ultimaAtualizacao + ";" + itensPedido; 
	}
    
    

    public List<ItemPedido> getItens() {
        return itens;
    }

    public LocalDateTime getUltimaAtualizacao() {
        return ultimaAtualizacao;
    }
    
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public void setUltimaAtualizacao(LocalDateTime ultimaAtualizacao) {
		this.ultimaAtualizacao = ultimaAtualizacao;
	}

	public void setItens(List<ItemPedido> itens) {
		this.itens = itens;
	}
}
