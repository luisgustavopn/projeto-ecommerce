package br.com.ecommerce.model.pagamento;

import java.util.Date;

public class PagamentoCartaoCredito extends Pagamento {
	
	private String numero;
	private String nomeTitular;
	private String cv;
	private Date vencimento;
	private int parcelas;
	
	public PagamentoCartaoCredito(String numero, String nomeTitular, int parcelas) {
		this.numero = numero;
		this.nomeTitular = nomeTitular;
		this.parcelas = parcelas;
	}

	@Override
	public boolean processar(double valorTotal) {
		return false;
	}

	@Override
	public double calcularValorFinal(double valorBase) {
		return 0;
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

	public Date getVencimento() {
		return vencimento;
	}

	public void setVencimento(Date vencimento) {
		this.vencimento = vencimento;
	}

	public int getParcelas() {
		return parcelas;
	}

	public void setParcelas(int parcelas) {
		this.parcelas = parcelas;
	}

}
