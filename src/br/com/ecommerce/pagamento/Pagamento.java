package br.com.ecommerce.pagamento;

public abstract class Pagamento {
	
	public abstract boolean processar(double valorTotal);
	public abstract double calcularValorFinal(double valorBase);

}
