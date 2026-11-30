package br.com.ecommerce.model.usuario;

import java.util.ArrayList;
import java.util.List;

import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.model.pedido.Carrinho;
import br.com.ecommerce.model.pedido.Pedido;
import br.com.ecommerce.util.ObjetoSerializavel;

public class Usuario implements ObjetoSerializavel {

	private String id;
	private String nome;
	private String email;
	private String senha;
	private String cpf;
	private int pontosFidelidades;
	private Carrinho carrinho;
	private List<Endereco> enderecos;
	private List<String> permissoes;
	private String matricula;
	private String setor;

	public Usuario(String id, String nome, String email, String senha, String cpf) {
		this.id = id;
		this.nome = nome;
		this.email = email;
		this.senha = senha;
		this.cpf = cpf;
		this.pontosFidelidades = 0;
		this.carrinho = new Carrinho();
		this.enderecos = new ArrayList<>();
		this.permissoes = new ArrayList<>();
	}

	public boolean autenticar(String senhaInput) {
		return this.senha != null && this.senha.equals(senhaInput);
	}

	public void adicionarPermissao(String permissao) {
		if (permissao != null && !this.permissoes.contains(permissao)) {
			this.permissoes.add(permissao);
		}
	}

	public boolean temPermissao(String permissao) {
		return this.permissoes.contains(permissao);
	}

	public boolean isAdmin() {
		return this.permissoes.contains("CADASTRAR_PRODUTO") || this.matricula != null;
	}

	public void adicionarEndereco(Endereco endereco) {
		if (endereco == null) {
			throw new IllegalArgumentException("O endereço não pode ser nulo!");
		}
		this.enderecos.add(endereco);
	}

	public void adicionarPontosFidelidade(int pontos) {
		if (pontos > 0) {
			this.pontosFidelidades += pontos;
		}
	}

	public boolean resgatarPontosFidelidade(int pontos) {
		if (pontos > 0 && this.pontosFidelidades >= pontos) {
			this.pontosFidelidades -= pontos;
			return true;
		}
		return false;
	}

	public void autorizarEstorno(Pedido pedido) {
		if (!temPermissao("AUTORIZAR_ESTORNO")) {
			throw new IllegalStateException("Usuário não possui permissão para estornar pedidos.");
		}
		if (pedido == null) {
			throw new IllegalArgumentException("Pedido inválido para estorno.");
		}
		pedido.cancelarPedido();
	}

	@Override
	public String formatarLinhaArquivo() {
		String permsStr = String.join(",", permissoes);
		String matStr = (matricula != null) ? matricula : "N/A";
		String setStr = (setor != null) ? setor : "N/A";
		String setCarr = carrinho != null ? carrinho.getId() : "N/A";
		return id + ";" + nome + ";" + email + ";" + senha + ";" + cpf + ";" + pontosFidelidades + ";" + matStr + ";" + setStr + ";" + permsStr + ";" + setCarr;
	}

	public String getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getEmail() {
		return email;
	}

	public String getCpf() {
		return cpf;
	}

	public int getPontosFidelidades() {
		return pontosFidelidades;
	}

	public Carrinho getCarrinho() {
		return carrinho;
	}

	public List<Endereco> getEnderecos() {
		return enderecos;
	}

	public List<String> getPermissoes() {
		return new ArrayList<>(permissoes);
	}

	public String getMatricula() {
		return matricula;
	}

	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}

	public String getSetor() {
		return setor;
	}

	public void setSetor(String setor) {
		this.setor = setor;
	}

	public void setCarrinho(Carrinho carrinho) {
		this.carrinho = carrinho;
	}
	
}