package br.com.ecommerce.model;

import br.com.ecommerce.util.ObjetoSerializavel;

public class Endereco implements ObjetoSerializavel {
    private String cep;
    private String logradouro;
    private String numero;
    private String cidade;
    private String uf;

    public Endereco(String cep, String logradouro, String numero, String cidade, String uf) {
        this.cep = cep;
        this.logradouro = logradouro;
        this.numero = numero;
        this.cidade = cidade;
        this.uf = uf;
    }

	public String getCep() {
		return cep;
	}

	public void setCep(String cep) {
		this.cep = cep;
	}

	public String getLogradouro() {
		return logradouro;
	}

	public void setLogradouro(String logradouro) {
		this.logradouro = logradouro;
	}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public String getCidade() {
		return cidade;
	}

	public void setCidade(String cidade) {
		this.cidade = cidade;
	}

	public String getUf() {
		return uf;
	}

	public void setUf(String uf) {
		this.uf = uf;
	}

    @Override
    public String toString() {
        return logradouro + ", " + numero + " - " + cidade + "/" + uf + " (CEP: " + cep + ")";
    }

	@Override
	public String formatarLinhaArquivo() {
		return cep + ";" + logradouro + ";" + numero + ";" + cidade + ";" + uf;
	}
}

