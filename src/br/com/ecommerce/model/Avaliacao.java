package br.com.ecommerce.model;

import java.time.LocalDate;

import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.usuario.Cliente;

public class Avaliacao {
	
	private Long id;
	private int nota;
	private String comentario;
	private LocalDate dataAvaliacao;
	private Cliente cliente;
	private Produto produto;
	
	public Avaliacao(Long id, int nota, String comentario, Cliente autor, Produto produto) {
		this.id = id;
		this.nota = nota;
		this.comentario = comentario;
		this.cliente = autor;
		this.produto = produto;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public int getNota() {
		return nota;
	}

	public void setNota(int nota) {
		this.nota = nota;
	}

	public String getComentario() {
		return comentario;
	}

	public void setComentario(String comentario) {
		this.comentario = comentario;
	}

	public LocalDate getDataAvaliacao() {
		return dataAvaliacao;
	}

	public void setDataAvaliacao(LocalDate dataAvaliacao) {
		this.dataAvaliacao = dataAvaliacao;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public Produto getProduto() {
		return produto;
	}

	public void setProduto(Produto produto) {
		this.produto = produto;
	}
	
}
