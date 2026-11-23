package br.com.ecommerce.model.usuario;

import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.model.usuario.Usuario;

import java.util.ArrayList;
import java.util.List;

public class Cliente extends Usuario {
    private String cpf;
    private int pontosFidelidades;
    private Carrinho carrinho;
    private List<Endereco> enderecos;

    public Cliente(String id, String nome, String email, String senha, String cpf){
        super(id, nome, email, senha);
        this.cpf = cpf;
        this.pontosFidelidades = 0;
        this.carrinho = new Carrinho();
        this.enderecos = new ArrayList<>();
    }

    @Override
    public List<String> getPermissoes(){
        List<String> permissoes = new ArrayList<>();
        permissoes.add("COMPRAR_PRODUTO");
        permissoes.add("GERENCIAR_CARRINHO");
        permissoes.add("AVALIAR_PRODUTO");
        return permissoes;
    }

    public void adicionarEndereco(Endereco endereco){
        if(endereco == null){
            throw new IllegalArgumentException("O endereço não pode ser nulo!");
        }
        this.enderecos.add(endereco);
    }

    public void adicionarPontosFidelidade(int pontos){
        if(pontos > 0){
            this.pontosFidelidades += pontos;
        }
    }

    public boolean resgatarPontosFidelidade(int pontos){
        if(pontos > 0 && this.pontosFidelidades >= pontos){
            this.pontosFidelidades -= pontos;
            return true;
        }
        return false;
    }

    public String getCpf(){ return cpf; }

    public int getPontosFidelidades() { return pontosFidelidades; }

    public Carrinho getCarrinho(){ return carrinho; }

    public List<Endereco> getEndereco(){ return new ArrayList<>(enderecos); }
}

