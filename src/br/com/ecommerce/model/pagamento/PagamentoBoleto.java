package br.com.ecommerce.model.pagamento;

import java.time.LocalDate;

public class PagamentoBoleto extends Pagamento {
	
	private String linhaDigitavel;
	private LocalDate dataVencimento;
	
	public PagamentoBoleto(LocalDate dataVencimento) {
		this.dataVencimento = dataVencimento;
	}

	@Override
	public boolean processar(double valorTotal) {
		return false;
	}

	@Override
	public double calcularValorFinal(double valorBase) {
		return 0;
	}
	
	public String getLinhaDigitavel() {
		return linhaDigitavel;
	}

	public void setLinhaDigitavel(String linhaDigitavel) {
		this.linhaDigitavel = linhaDigitavel;
	}

	public LocalDate getDataVencimento() {
		return dataVencimento;
	}

	public void setDataVencimento(LocalDate dataVencimento) {
		this.dataVencimento = dataVencimento;
	}

}
