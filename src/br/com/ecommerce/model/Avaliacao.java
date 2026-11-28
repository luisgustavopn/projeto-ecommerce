package br.com.ecommerce.model;

import java.time.LocalDate;

import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.usuario.Usuario;

public class Avaliacao {

	private Long id;
	private int nota;
	private String comentario;
	private LocalDate dataAvaliacao;
	private Usuario autor;
	private Produto produto;

	public Avaliacao(Long id, int nota, String comentario, Usuario autor, Produto produto) {
		this.id = id;
		this.nota = nota;
		this.comentario = comentario;
		this.autor = autor;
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

	public Usuario getAutor() {
		return autor;
	}

	public void setAutor(Usuario autor) {
		this.autor = autor;
	}

	public Produto getProduto() {
		return produto;
	}

	public void setProduto(Produto produto) {
		this.produto = produto;
	}
}