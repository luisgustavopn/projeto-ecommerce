package br.com.ecommerce.model.pagamento;

import java.time.LocalDate;

public class PagamentoCartaoCredito extends Pagamento {
	
	private String numero;
	private String nomeTitular;
	private String cv;
	private LocalDate vencimento;
	private int parcelas;
	
	public PagamentoCartaoCredito(String numero, String nomeTitular, int parcelas) {
		this.numero = numero;
		this.nomeTitular = nomeTitular;
		this.parcelas = parcelas;
	}

	@Override
	public boolean processar(double valorTotal) {
		
		if(valorTotal <= 0) {
			return false;
		}
		
		if(numero == null || numero.isEmpty()) {
			return false;
		}
		
		if(nomeTitular == null || nomeTitular.isEmpty()) {
			return false;
		}
		
		if(cv == null || cv.isEmpty()) {
			return false;
		}
		
		if(vencimento == null || LocalDate.now().isAfter(vencimento)) {
			 System.out.println("Cartão vencido ou inválido!");
			 return false;
		}
		
		if(parcelas <= 0 || parcelas > 12) {
			return false;
		}
		
		System.out.println("Pagamento no Cartão de Crédito processado!");
        System.out.println("Titular: " + nomeTitular);
        System.out.println("Parcelas: " + parcelas);
		
		return true;
	}

	@Override
	public double calcularValorFinal(double valorBase) {
		
		if(parcelas <= 0) {
			throw new IllegalArgumentException("Quantidade de parcelas inválida!");	
		}
		
		if(parcelas > 3) {
			return valorBase * 1.05;
		}
		
		return valorBase;
	}
	
	@Override
	public String formatarLinhaArquivo() {
		return getId() + ";cc;" + this.numero + ";" + this.nomeTitular + ";" + this.cv + ";" + this.vencimento + ";" + this.parcelas;
	}
	

	@Override
	public String toString() {
		return "(Cartão de Crédito) - número: " + numero + ", Nome do Titular: " + nomeTitular + ", cv: " + cv
				+ ", vencimento: " + vencimento + ", Parcelas: " + parcelas;
	}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public String getNomeTitular() {
		return nomeTitular;
	}

	public void setNomeTitular(String nomeTitular) {
		this.nomeTitular = nomeTitular;
	}

	public String getCv() {
		return cv;
	}

	public void setCv(String cv) {
		this.cv = cv;
	}

	public LocalDate getVencimento() {
		return vencimento;
	}

	public void setVencimento(LocalDate vencimento) {
		this.vencimento = vencimento;
	}

	public int getParcelas() {
		return parcelas;
	}

	public void setParcelas(int parcelas) {
		this.parcelas = parcelas;
	}

}
