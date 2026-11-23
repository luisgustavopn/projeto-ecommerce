package br.com.ecommerce.model.usuario;

import java.util.List;

public abstract class Usuario {
    protected String id;
    protected String nome;
    protected String email;
    protected String senha;

    public Usuario(String id, String nome, String email, String senha){
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    public boolean autenticar(String senhaInput){
        return this.senha != null && this.senha.equals(senhaInput);
    }

    public abstract List<String> getPermissoes();

    public String getId(){
        return id;
    }

    public String getNome(){
        return nome;
    }

    public void setNome(String nome){
        this.nome = nome;
    }

    public String getEmail(){
        return email;
    }
}

