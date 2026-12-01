package br.com.ecommerce.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.ecommerce.model.pedido.Carrinho;
import br.com.ecommerce.model.pedido.ItemPedido;
import br.com.ecommerce.util.PersistenciaUtil;

public class CarrinhoService {
	
	private static final String ARQUIVO_CARRINHOS = "carrinhos.txt"; 
	PersistenciaUtil persistencia;
	ItemPedidoService itemPedidoService;
	List<Carrinho> carrinhos;
	
	public CarrinhoService(ItemPedidoService itemPedidoService) {
		this.persistencia = new PersistenciaUtil();
		this.itemPedidoService = itemPedidoService;
		this.carrinhos = new ArrayList<>();
		carregarCarrinhos();
	}
	
	public void salvarCarrinho(Carrinho c) {
		c.setId("CARR-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
		carrinhos.add(c);
		persistencia.salvarObjeto(c, ARQUIVO_CARRINHOS);
	}

	public void editarCarrinho(Carrinho editado) {
		int indice = -1;
		for (int i = 0; i < carrinhos.size(); i++) {
			if (carrinhos.get(i).getId().equals(editado.getId())) {
				indice = i;
				break;
			}
		}

		if (indice != -1) {
			Carrinho antigo = carrinhos.get(indice);
			carrinhos.set(indice, editado);
			persistencia.editarObjeto(antigo, editado, ARQUIVO_CARRINHOS);
		} else {
			carrinhos.add(editado);
			persistencia.salvarObjeto(editado, ARQUIVO_CARRINHOS);
		}
	}
	
	public Carrinho buscarCarrinhoPeloId(String idCarrinho) {
		
		for(Carrinho c: carrinhos) {
			if(c.getId().equals(idCarrinho)){
				return c;
			}
		}
		
		return null;
		
	}
	
	public void carregarCarrinhos() {
		
		List<String> linhas = persistencia.lerArquivo(ARQUIVO_CARRINHOS);
		
		for(String linha: linhas) {
			
			String[] partes = linha.split(";");
			
			Carrinho c = new Carrinho();
			c.setId(partes[0]);
			c.setUltimaAtualizacao(LocalDateTime.parse(partes[1]));
			
			if(!partes[2].equals("N/A")) {
				String[] itensId = partes[2].split(",");
				
				for(String id: itensId) {
					ItemPedido i = itemPedidoService.buscarItemPedidoPeloId(id);
					c.getItens().add(i);
				}
			}
			
			carrinhos.add(c);
		}
		
	}
	
	
	
	

}
