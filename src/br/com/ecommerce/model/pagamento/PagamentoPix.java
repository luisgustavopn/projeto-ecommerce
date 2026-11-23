package br.com.ecommerce.model.pagamento;

public class PagamentoPix extends Pagamento {
	
	private String chavePixDestino;
	private String codigoCopiaCola;
	
	public PagamentoPix(String chavePixDestino) {
		this.chavePixDestino = chavePixDestino;
	}

	@Override
	public boolean processar(double valorTotal) {
		return false;
	}

	@Override
	public double calcularValorFinal(double valorBase) {
		return 0;
	}

	public String getChavePixDestino() {
		return chavePixDestino;
	}

	public void setChavePixDestino(String chavePixDestino) {
		this.chavePixDestino = chavePixDestino;
	}

	public String getCodigoCopiaCola() {
		return codigoCopiaCola;
	}

	public void setCodigoCopiaCola(String codigoCopiaCola) {
		this.codigoCopiaCola = codigoCopiaCola;
	}

}
