package br.com.ecommerce.model.pagamento;

public class PagamentoPix extends Pagamento {
	
	private String chavePixDestino;
	private String codigoCopiaCola;
	
	public PagamentoPix(String chavePixDestino) {
		this.chavePixDestino = chavePixDestino;
	}

	@Override
	public boolean processar(double valorTotal) {
		
		if(valorTotal <= 0) {
			return false;			
		}
		
		if(chavePixDestino == null || chavePixDestino.isEmpty()) {
			return false;
		}
		
		this.codigoCopiaCola = "PIX-" + chavePixDestino + "-" + valorTotal;
		System.out.println("Pagamento pix processado!");
		System.out.println("Código Pix: " + codigoCopiaCola);
		
		return true;
	}

	@Override
	public double calcularValorFinal(double valorBase) {
		return valorBase;
	}
	
	@Override
	public String formatarLinhaArquivo() {
		return getId() + ";p;" + this.chavePixDestino + ";" + this.codigoCopiaCola;
	}
	
	@Override
	public String toString() {
		return "(Pix) - Chave pix de destino: " + chavePixDestino + ", Código Pix: " + codigoCopiaCola;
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
