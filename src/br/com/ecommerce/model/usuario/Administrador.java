package br.com.ecommerce.model.usuario;

import br.com.ecommerce.model.usuario.Cliente;

import java.util.List;

public class Administrador extends Cliente {
    private String matricula;
    private String setor;

    public Administrador(String id, String nome, String email, String senha, String cpf, String matricula, String setor){
        super(id, nome, email, senha, cpf);
        this.matricula = matricula;
        this.setor = setor;
    }

    @Override
    public List<String> getPermissoes(){
        List<String> permissoes = super.getPermissoes();
        permissoes.add("CADASTRAR_PRODUTO");
        permissoes.add("GERENCIAR_ESTOQUE");
        permissoes.add("AVANCAR_STATUS_PEDIDO");
        permissoes.add("AUTORIZAR_ESTORNO");
        return permissoes;
    }

    public void autorizarEstorno(Pedido pedido){
        if(pedido == null){
            throw new IllegalArgumentException("Pedido inválido para estorno.");
        }
        pedido.cancelarPedido();
    }

    public String getMatricula(){ return matricula; }

    public String getSetor(){ return setor; }

    public void setSetor(String setor){ this.setor = setor; }
}

