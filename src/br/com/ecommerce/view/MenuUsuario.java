package br.com.ecommerce.view;

import java.util.Scanner;

import br.com.ecommerce.enums.UnidadeFederativa;
import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.util.PersistenciaUtil;

public class MenuUsuario {

    private Scanner scanner;
    private PersistenciaUtil persistencia;

    public MenuUsuario(Scanner scanner) {
        this.scanner = scanner;
        this.persistencia = new PersistenciaUtil();
    }

    public void exibirPerfil(Usuario usuario) {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n==================================================");
            System.out.println("  MEU PERFIL E ENDEREÇOS");
            System.out.println("==================================================");
            System.out.println("ID: " + usuario.getId());
            System.out.println("Nome: " + usuario.getNome());
            System.out.println("E-mail: " + usuario.getEmail());
            System.out.println("CPF: " + usuario.getCpf());
            System.out.println("Pontos Fidelidade: " + usuario.getPontosFidelidades() + " pts");

            if (usuario.isAdmin()) {
                System.out.println("Matrícula: " + usuario.getMatricula() + " | Setor: " + usuario.getSetor());
            }

            System.out.println("\nEndereços Cadastrados:");
            if (usuario.getEnderecos().isEmpty()) {
                System.out.println("  (Nenhum endereço cadastrado)");
            } else {
                int i = 1;
                for (Endereco end : usuario.getEnderecos()) {
                    System.out.println("  [" + i++ + "] " + end.toString());
                }
            }
            System.out.println("--------------------------------------------------");
            System.out.println("1 - Adicionar Novo Endereço");
            System.out.println("2 - Editar Meu Nome");
            System.out.println("0 - Voltar ao Menu Principal");
            System.out.println("--------------------------------------------------");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1:
                    cadastrarEndereco(usuario);
                    break;
                case 2:
                    System.out.print("Digite o novo nome: ");
                    String novoNome = scanner.nextLine();
                    usuario.setNome(novoNome);
                    System.out.println("[OK] Nome atualizado com sucesso!");
                    break;
                case 0:
                    break;
                default:
                    System.out.println("[AVISO] Opção inválida!");
            }
        }
    }

    private void cadastrarEndereco(Usuario usuario) {
        System.out.println("\n--- NOVO ENDEREÇO ---");
        System.out.print("CEP: ");
        String cep = scanner.nextLine();
        System.out.print("Logradouro (Rua/Av): ");
        String logradouro = scanner.nextLine();
        System.out.print("Número: ");
        String numero = scanner.nextLine();
        System.out.print("Cidade: ");
        String cidade = scanner.nextLine();

        UnidadeFederativa uf;
        while(true){
            try{
                System.out.print("UF (ex: RN): ");

                String inputUF = scanner.nextLine();

                uf = UnidadeFederativa.valueOf(inputUF);

                break;
            }catch (IllegalArgumentException exception){
                System.out.println("Sigla inválida!");
            }
        }

        Endereco novoEndereco = new Endereco(cep, logradouro, numero, cidade, uf);
        usuario.adicionarEndereco(novoEndereco);
        persistencia.salvarObjeto(novoEndereco, "enderecos.txt");
        System.out.println("[OK] Endereço adicionado com sucesso!");
    }

    private int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}