package br.com.ecommerce.model;

import java.time.LocalDate;

import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.util.ObjetoSerializavel;

public class Avaliacao implements ObjetoSerializavel {

	private Long id;
	private int nota;
	private String comentario;
	private LocalDate dataAvaliacao;
	private Usuario autor;
	private Produto produto;

	public Avaliacao(Long id, int nota, String comentario, Usuario autor, Produto produto) {
		if (nota < 1 || nota > 5) {
			throw new IllegalArgumentException("A nota da avaliação deve ser entre 1 e 5.");
		}
		if (autor == null) {
			throw new IllegalArgumentException("O autor da avaliação não pode ser nulo.");
		}
		if (produto == null) {
			throw new IllegalArgumentException("O produto avaliado não pode ser nulo.");
		}

		this.id = id;
		this.nota = nota;
		this.comentario = comentario;
		this.dataAvaliacao = LocalDate.now();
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
		if (nota < 1 || nota > 5) {
			throw new IllegalArgumentException("A nota da avaliação deve ser entre 1 e 5.");
		}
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

	@Override
	public String formatarLinhaArquivo() {
		return id + ";" + nota + ";" + comentario + ";" + dataAvaliacao + ";" + autor.getId() + ";" + produto.getId();
	}

	@Override
	public String toString() {
		return "Nota " + nota + "/5 - " + autor.getNome() + ": \"" + comentario + "\" (" + dataAvaliacao + ")";
	}
}
