package br.com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.ecommerce.exception.AcessoNegadoException;
import br.com.ecommerce.exception.AutenticacaoInvalidaException;
import br.com.ecommerce.model.pedido.Carrinho;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.util.ObjetoSerializavel;
import br.com.ecommerce.util.PersistenciaUtil;

public class UsuarioService {

    private static final String ARQUIVO_USUARIOS = "usuarios.txt";
    private List<Usuario> usuarios;
    private PersistenciaUtil persistencia;
    private CarrinhoService carrinhoService;

    public UsuarioService(CarrinhoService carrinhoService) {
        this.persistencia = new PersistenciaUtil();
        this.carrinhoService = carrinhoService;
        this.usuarios = new ArrayList<>();
        carregarUsuarios();
    }

    private void carregarUsuarios() {
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_USUARIOS);
        for (String linha : linhas) {
            String[] partes = linha.split(";");
            if (partes.length >= 10) {
                Usuario u = new Usuario(partes[0], partes[1], partes[2], partes[3], partes[4]);
                u.adicionarPontosFidelidade(Integer.parseInt(partes[5]));
                if (!partes[6].equals("N/A")) u.setMatricula(partes[6]);
                if (!partes[7].equals("N/A")) u.setSetor(partes[7]);

                if (!partes[8].isEmpty()) {
                    for (String perm : partes[8].split(",")) {
                        u.adicionarPermissao(perm);
                    }
                }
                
                Carrinho c = carrinhoService.buscarCarrinhoPeloId(partes[9]);
                u.setCarrinho(c != null ? c : new Carrinho());
                
                usuarios.add(u);
            }
        }
    }

    public Usuario cadastrarCliente(String nome, String email, String senha, String cpf) {
        validarEmailDuplicado(email);
        String id = "CLI-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        Usuario cliente = new Usuario(id, nome, email, senha, cpf);
        atribuirPermissoesCliente(cliente);
        
        Carrinho c = new Carrinho();
        carrinhoService.salvarCarrinho(c);
        
        usuarios.add(cliente);
        cliente.setCarrinho(c);
        
        persistencia.salvarObjeto(cliente, ARQUIVO_USUARIOS);
        return cliente;
    }

    public Usuario cadastrarAdmin(String nome, String email, String senha, String cpf, String matricula, String setor) {
        validarEmailDuplicado(email);
        String id = "ADM-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        Usuario admin = new Usuario(id, nome, email, senha, cpf);
        admin.setMatricula(matricula);
        admin.setSetor(setor);

        atribuirPermissoesCliente(admin);
        admin.adicionarPermissao("CADASTRAR_PRODUTO");
        admin.adicionarPermissao("GERENCIAR_ESTOQUE");
        admin.adicionarPermissao("AVANCAR_STATUS_PEDIDO");
        admin.adicionarPermissao("AUTORIZAR_ESTORNO");
        
        Carrinho c = new Carrinho();
        carrinhoService.salvarCarrinho(c);
        
        usuarios.add(admin);
        admin.setCarrinho(c);
        
        persistencia.salvarObjeto(admin, ARQUIVO_USUARIOS);
        return admin;
    }

    private void atribuirPermissoesCliente(Usuario usuario) {
        usuario.adicionarPermissao("COMPRAR_PRODUTO");
        usuario.adicionarPermissao("GERENCIAR_CARRINHO");
        usuario.adicionarPermissao("AVALIAR_PRODUTO");
    }

    private void validarEmailDuplicado(String email) {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("Já existe um usuário cadastrado com este e-mail.");
            }
        }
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
        if (usuario == null || !usuario.temPermissao(permissaoNecessaria)) {
            throw new AcessoNegadoException("Acesso negado! Permissão necessária: " + permissaoNecessaria);
        }
    }

    public void atualizarUsuarioNoArquivo(Usuario usuario) {
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_USUARIOS);
        for (String linha : linhas) {
            if (linha.startsWith(usuario.getId() + ";")) {
                ObjetoSerializavel antigo = () -> linha;
                persistencia.editarObjeto(antigo, usuario, ARQUIVO_USUARIOS);
                return;
            }
        }
    }

    public List<Usuario> getUsuarios() {
        return new ArrayList<>(usuarios);
    }
}
