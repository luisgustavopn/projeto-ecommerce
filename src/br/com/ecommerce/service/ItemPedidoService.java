package br.com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;

import br.com.ecommerce.model.pedido.ItemPedido;
import br.com.ecommerce.util.PersistenciaUtil;

public class ItemPedidoService {
	
	private static final String ARQUIVO_ITENSPEDIDOS = "itensPedidos.txt";
	PersistenciaUtil persistencia;
	List<ItemPedido> itensPedidos;
	
	public ItemPedidoService() {
		this.persistencia = new PersistenciaUtil();
		this.itensPedidos = new ArrayList<>();
	}
	
	//implementar aqui a função que carrega a lista de ItemPedido
	
	public ItemPedido buscarItemPedidoPeloId(String idItemPedido) {
		
		for (ItemPedido i : itensPedidos) {

			String[] partes = i.formatarLinhaArquivo().split(";");

			if (partes[0].equals(idItemPedido)) {
				return i;
			}
		}

		return null;

	}
	
}
