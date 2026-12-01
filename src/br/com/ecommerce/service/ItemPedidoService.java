package br.com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.ecommerce.model.pedido.ItemPedido;
import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.util.PersistenciaUtil;

public class ItemPedidoService {
	
	private static final String ARQUIVO_ITENSPEDIDOS = "itensPedidos.txt";
	PersistenciaUtil persistencia;
	ProdutoService produtoService;
	List<ItemPedido> itensPedidos;
	
	public ItemPedidoService(ProdutoService produtoService) {
		this.persistencia = new PersistenciaUtil();
		this.produtoService = produtoService;
		this.itensPedidos = new ArrayList<>();
		carregarItensPedidos();
	}
	
	public void salvarItemPedido(ItemPedido i) {
		i.setId("ITEM-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
		itensPedidos.add(i);
		persistencia.salvarObjeto(i, ARQUIVO_ITENSPEDIDOS);
	}
	
	public void editarItemPedido(ItemPedido editado) {
		ItemPedido antigo = buscarItemPedidoPeloId(editado.getId());
		int indice = itensPedidos.indexOf(antigo);
		itensPedidos.set(indice, editado);
		persistencia.editarObjeto(antigo, editado, ARQUIVO_ITENSPEDIDOS);
	}
	
	public void removerItemPedido(ItemPedido i) {
		itensPedidos.remove(i);
		persistencia.removerObjeto(i, ARQUIVO_ITENSPEDIDOS);
	}
	
	public void carregarItensPedidos() {
		List<String> linhas = persistencia.lerArquivo(ARQUIVO_ITENSPEDIDOS);

		for (String linha : linhas) {

			String[] partes = linha.split(";");
			
			Produto p = produtoService.buscarProdutoPeloId(partes[1]);
			ItemPedido i = new ItemPedido(p, Integer.parseInt(partes[2]));
			i.setId(partes[0]);
			i.setPreco(Double.parseDouble(partes[3]));
			
			i.setProduto(p);

			itensPedidos.add(i);
		}
		
	}
	
	public ItemPedido buscarItemPedidoPeloId(String idItemPedido) {
		
		for (ItemPedido i : itensPedidos) {
			if (i.getId().equals(idItemPedido)) {
				return i;
			}
		}

		return null;

	}
	
}
