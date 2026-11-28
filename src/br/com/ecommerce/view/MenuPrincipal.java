package br.com.ecommerce.view;

import java.util.Scanner;

import br.com.ecommerce.exception.AcessoNegadoException;
import br.com.ecommerce.exception.AutenticacaoInvalidaException;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.service.AuthService;

public class MenuPrincipal {

    private Scanner scanner;
    private AuthService authService;
    private MenuUsuario menuUsuario;

    public MenuPrincipal() {
        this.scanner = new Scanner(System.in);
        this.authService = new AuthService();
        this.menuUsuario = new MenuUsuario(scanner);
    }

    // Construtor extra caso o Job do Wermesson crie o AuthService no Main e passe para cá
    public MenuPrincipal(AuthService authService) {
        this.scanner = new Scanner(System.in);
        this.authService = authService;
        this.menuUsuario = new MenuUsuario(scanner);
    }

    public void iniciar() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n==================================================");
            System.out.println("          E-COMMERCE POO - SISTEMA DE VENDAS");
            System.out.println("==================================================");
            System.out.println("1 - Entrar (Login)");
            System.out.println("2 - Realizar Cadastro");
            System.out.println("0 - Sair do Sistema");
            System.out.println("--------------------------------------------------");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1:
                    realizarLogin();
                    break;
                case 2:
                    realizarCadastro();
                    break;
                case 0:
                    System.out.println("Encerrando o sistema. Até logo!");
                    break;
                default:
                    System.out.println("[AVISO] Opção inválida!");
            }
        }
    }

    private void realizarLogin() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("E-mail: ");
        String email = scanner.nextLine();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();

        try {
            Usuario usuarioLogado = authService.autenticar(email, senha);
            System.out.println("\n[OK] Login realizado com sucesso! Bem-vindo, " + usuarioLogado.getNome() + ".");
            exibirMenuLogado(usuarioLogado);
        } catch (AutenticacaoInvalidaException e) {
            System.out.println("\n[ERRO DE AUTENTICAÇÃO] " + e.getMessage());
        }
    }

    private void realizarCadastro() {
        System.out.println("\n--- CADASTRO DE CLIENTE ---");
        System.out.print("Nome completo: ");
        String nome = scanner.nextLine();
        System.out.print("E-mail: ");
        String email = scanner.nextLine();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine();

        try {
            Usuario novo = authService.cadastrarCliente(nome, email, senha, cpf);
            System.out.println("\n[OK] Cadastro concluído! Seu ID é: " + novo.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERRO NO CADASTRO] " + e.getMessage());
        }
    }

    private void exibirMenuLogado(Usuario usuario) {
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n==================================================");
            if (usuario.isAdmin()) {
                System.out.println("  MENU PRINCIPAL | Perfil: ADMINISTRADOR (Matrícula: " + usuario.getMatricula() + ")");
            } else {
                System.out.println("  MENU PRINCIPAL | Perfil: CLIENTE");
            }
            System.out.println("  Usuário: " + usuario.getNome() + " | Pontos: " + usuario.getPontosFidelidades() + " pts");
            System.out.println("==================================================");

            // Opções exibidas para quem possui permissão de compra
            if (usuario.temPermissao("COMPRAR_PRODUTO")) {
                System.out.println("[ÁREA DE COMPRAS]");
                System.out.println("1 - Explorar Catálogo de Produtos");
                System.out.println("2 - Meu Carrinho");
                System.out.println("3 - Meus Pedidos e Avaliações");
                System.out.println("4 - Meu Perfil e Endereços");
            }

            // Opções exibidas apenas para quem possui permissão administrativa
            if (usuario.temPermissao("CADASTRAR_PRODUTO")) {
                System.out.println("\n[PAINEL ADMINISTRATIVO]");
                System.out.println("5 - Cadastrar Novo Produto");
                System.out.println("6 - Gerenciar Estoque");
                System.out.println("7 - Avançar Status de Pedidos");
                System.out.println("8 - Autorizar Estorno de Pedido");
            }

            System.out.println("\n0 - Deslogar (Sair da conta)");
            System.out.println("--------------------------------------------------");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            try {
                switch (opcao) {
                    case 1:
                        authService.validarPermissao(usuario, "COMPRAR_PRODUTO");
                        System.out.println("[EM BREVE] Integração com Catálogo de Produtos...");
                        break;
                    case 2:
                        authService.validarPermissao(usuario, "GERENCIAR_CARRINHO");
                        System.out.println("[EM BREVE] Integração com Carrinho de Compras...");
                        break;
                    case 3:
                        authService.validarPermissao(usuario, "COMPRAR_PRODUTO");
                        System.out.println("[EM BREVE] Integração com Histórico de Pedidos...");
                        break;
                    case 4:
                        menuUsuario.exibirPerfil(usuario);
                        break;
                    case 5:
                        authService.validarPermissao(usuario, "CADASTRAR_PRODUTO");
                        System.out.println("[EM BREVE] Integração com Cadastro de Produto...");
                        break;
                    case 6:
                        authService.validarPermissao(usuario, "GERENCIAR_ESTOQUE");
                        System.out.println("[EM BREVE] Integração com Controle de Estoque...");
                        break;
                    case 7:
                        authService.validarPermissao(usuario, "AVANCAR_STATUS_PEDIDO");
                        System.out.println("[EM BREVE] Integração com Atualização de Status...");
                        break;
                    case 8:
                        authService.validarPermissao(usuario, "AUTORIZAR_ESTORNO");
                        System.out.println("[EM BREVE] Integração com Estorno de Pedidos...");
                        break;
                    case 0:
                        System.out.println("Deslogando...");
                        break;
                    default:
                        System.out.println("[AVISO] Opção inválida!");
                }
            } catch (AcessoNegadoException e) {
                System.out.println("\n[ACESSO NEGADO] " + e.getMessage());
            }
        }
    }

    private int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}