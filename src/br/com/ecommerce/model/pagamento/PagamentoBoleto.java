package br.com.ecommerce.model.pagamento;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class PagamentoBoleto extends Pagamento {
	
	private String linhaDigitavel;
	private LocalDate dataVencimento;
	
	public PagamentoBoleto(LocalDate dataVencimento) {
		this.dataVencimento = dataVencimento;
	}

	@Override
	public boolean processar(double valorTotal) {
		
		if(valorTotal <= 0) {
			return false;			
		}
		
		if(dataVencimento == null) {
			return false;
		}
		
		if(LocalDate.now().isAfter(dataVencimento)) {
			System.out.println("Boleto vencido!");
			return false;
		}
		
		this.linhaDigitavel = gerarLinhaDigitavel();
		
		System.out.println("Boleto gerado com sucesso!");
        System.out.println("Linha digitável: " + linhaDigitavel);
        System.out.println("Vencimento: " + dataVencimento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        
        return true;
	}

	@Override
	public double calcularValorFinal(double valorBase) {
		return valorBase;
	}

	private String gerarLinhaDigitavel() {
	
	    Random random = new Random();
	
	    StringBuilder linha = new StringBuilder();
	
	    for (int i = 0; i < 47; i++) {
	        linha.append(random.nextInt(10));
	    }
	
	    return linha.substring(0, 5) + "." +
	           linha.substring(5, 10) + " " +
	           linha.substring(10, 15) + "." +
	           linha.substring(15, 21) + " " +
	           linha.substring(21, 26) + "." +
	           linha.substring(26, 32) + " " +
	           linha.substring(32, 33) + " " +
	           linha.substring(33, 47);
	}
	
	@Override
	public String formatarLinhaArquivo() {
		return getId() + ";b;" +  this.linhaDigitavel + ";" + this.dataVencimento;
	}

	@Override
	public String toString() {
		return "(Boleto) - Linha digitável: " + this.linhaDigitavel + ", Vencimento:" + this.dataVencimento;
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
