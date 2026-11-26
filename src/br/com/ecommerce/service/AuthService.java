package br.com.ecommerce.service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.ecommerce.exception.AcessoNegadoException;
import br.com.ecommerce.exception.AutenticacaoInvalidaException;
import br.com.ecommerce.model.usuario.Administrador;
import br.com.ecommerce.model.usuario.Cliente;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.util.PersistenciaUtil;

public class AuthService {

    private static final String ARQUIVO_USUARIOS = "usuarios.txt";
    private List<Usuario> usuarios;
    private PersistenciaUtil persistencia;

    public AuthService() {
        this.persistencia = new PersistenciaUtil();
        this.usuarios = new ArrayList<>();
        carregarUsuarios();
    }

    private void carregarUsuarios() {
        File arquivo = new File(ARQUIVO_USUARIOS);
        if (!arquivo.exists()) {
            // Admin padrão na primeira vez para facilitar os testes
            Administrador adminPadrao = new Administrador(
                    "ADM-01", "Teste Admin", "admin@loja.com", "1234", "000.000.000-00", "MAT-001", "TI"
            );
            usuarios.add(adminPadrao);
            persistencia.salvarObjeto(adminPadrao, ARQUIVO_USUARIOS);
            return;
        }

        List<String> linhas = persistencia.lerArquivo(ARQUIVO_USUARIOS);
        for (String linha : linhas) {
            String[] partes = linha.split(";");
            if (partes.length >= 7 && partes[0].equals("CLIENTE")) {
                Cliente c = new Cliente(partes[1], partes[2], partes[3], partes[4], partes[5]);
                c.adicionarPontosFidelidade(Integer.parseInt(partes[6]));
                usuarios.add(c);
            } else if (partes.length >= 8 && partes[0].equals("ADMIN")) {
                Administrador a = new Administrador(partes[1], partes[2], partes[3], partes[4], partes[5], partes[6], partes[7]);
                usuarios.add(a);
            }
        }
    }

    public Cliente cadastrarCliente(String nome, String email, String senha, String cpf) {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("Já existe um usuário cadastrado com este e-mail.");
            }
        }
        String id = "CLI-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        Cliente novoCliente = new Cliente(id, nome, email, senha, cpf);
        usuarios.add(novoCliente);
        persistencia.salvarObjeto(novoCliente, ARQUIVO_USUARIOS);
        return novoCliente;
    }

    public Usuario autenticar(String email, String senha) throws AutenticacaoInvalidaException {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email) && u.autenticar(senha)) {
                return u;
            }
        }
        throw new AutenticacaoInvalidaException("E-mail ou senha inválidos.");
    }

    public void validarPermissao(Usuario usuario, String permissaoNecessaria) throws AcessoNegadoException {
        if (usuario == null || !usuario.getPermissoes().contains(permissaoNecessaria)) {
            throw new AcessoNegadoException("Acesso negado! Você não possui a permissão: " + permissaoNecessaria);
        }
    }
}