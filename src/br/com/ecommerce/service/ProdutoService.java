package br.com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;

import br.com.ecommerce.model.produto.Produto;

public class ProdutoService {
	
	ProdutoDigitalService produtoDigitalService;
	ProdutoFisicoService produtoFisicoService;
	List<Produto> produtos;
	
	public ProdutoService(ProdutoDigitalService produtoDigitalService, ProdutoFisicoService produtoFisicoService) {
		this.produtoDigitalService = produtoDigitalService;
		this.produtoFisicoService = produtoFisicoService;
		produtos = new ArrayList<>();
		carregarProdutos();
	}
	
	public void carregarProdutos() {
		produtos.clear();
		
		for(Produto p: produtoDigitalService.carregarProdutosDigitais()) {
			produtos.add(p);
		}
		
		for(Produto p: produtoFisicoService.carregarProdutosFisicos()) {
			produtos.add(p);
		}
		
	}
	
	public Produto buscarProdutoPeloId(String idProduto) {
		produtos.clear();
		carregarProdutos();
		
		for(Produto p: produtos) {
			if(p.getId().equals(idProduto)) {
				return p;
			}
		}
		
		return null;
	}
	
	
}
