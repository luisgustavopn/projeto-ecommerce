package br.com.ecommerce.model.pagamento;

import br.com.ecommerce.util.ObjetoSerializavel;

public abstract class Pagamento implements ObjetoSerializavel {
	
	private String id;
	
	public abstract boolean processar(double valorTotal);
	public abstract double calcularValorFinal(double valorBase);
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	
	

}
