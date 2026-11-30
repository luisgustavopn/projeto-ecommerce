package br.com.ecommerce.view;

import java.util.List;
import java.util.Scanner;

import br.com.ecommerce.exception.TransicaoStatusInvalidaException;
import br.com.ecommerce.model.pedido.ItemPedido;
import br.com.ecommerce.model.pedido.Pedido;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.service.PedidoService;

public class MenuPedido {

    private Scanner scanner;
    private PedidoService pedidoService;

    public MenuPedido(Scanner scanner, PedidoService pedidoService) {
        this.scanner = scanner;
        this.pedidoService = pedidoService;
    }

    // Opção 3 - Meus Pedidos (Cliente)
    public void exibirMeusPedidos(Usuario usuario) {
        int opcao = -1;
        while (opcao != 0) {
            pedidoService.carregarPedidos();
            List<Pedido> meusPedidos = pedidoService.listarPorUsuario(usuario.getId());

            System.out.println("\n==================================================");
            System.out.println("  MEUS PEDIDOS");
            System.out.println("==================================================");

            if (meusPedidos.isEmpty()) {
                System.out.println("  (Você ainda não realizou nenhum pedido.)");
            } else {
                for (Pedido p : meusPedidos) {
                    System.out.println("\nID: " + p.getId() + " | Status: " + p.getStatus());
                    System.out.println("Data: " + p.getDataCriacao());
                    System.out.println("Frete: R$ " + p.getValorFrete()
                            + " | Desconto: R$ " + p.getValorDesconto()
                            + " | Total: R$ " + p.getValorTotal());
                    System.out.println("Itens:");
                    for (ItemPedido item : p.getItens()) {
                        System.out.println("  - " + item);
                    }
                }
            }

            System.out.println("\n--------------------------------------------------");
            System.out.println("1 - Cancelar um pedido");
            System.out.println("0 - Voltar ao Menu Principal");
            System.out.println("--------------------------------------------------");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            if (opcao == 1) {
                cancelarMeuPedido(usuario);
            } else if (opcao != 0) {
                System.out.println("[AVISO] Opção inválida!");
            }
        }
    }

    private void cancelarMeuPedido(Usuario usuario) {
        System.out.print("\nDigite o ID do pedido que deseja cancelar (ou 0 para voltar): ");
        String id = scanner.nextLine().trim();
        if (id.equals("0") || id.isEmpty()) {
            return;
        }

        Pedido pedido = pedidoService.buscarPorId(id);
        if (pedido == null || !pedido.getUsuario().getId().equals(usuario.getId())) {
            System.out.println("[ERRO] Pedido não encontrado na sua conta.");
            return;
        }

        try {
            pedidoService.cancelarPedido(pedido);
            System.out.println("[OK] Pedido " + pedido.getId() + " cancelado com sucesso!");
        } catch (TransicaoStatusInvalidaException | IllegalArgumentException e) {
            System.out.println("[ERRO] " + e.getMessage());
        }
    }

    // Opção 7 - Avançar Status de Pedidos (Admin)
    public void avancarStatusPedidos() {
        pedidoService.carregarPedidos();
        List<Pedido> todosPedidos = pedidoService.getPedidos();

        System.out.println("\n==================================================");
        System.out.println("  AVANÇAR STATUS DE PEDIDOS (ADMIN)");
        System.out.println("==================================================");

        if (todosPedidos.isEmpty()) {
            System.out.println("  (Nenhum pedido cadastrado no sistema.)");
            return;
        }

        for (Pedido p : todosPedidos) {
            System.out.println("  " + p);
        }

        System.out.println("--------------------------------------------------");
        System.out.print("Digite o ID do pedido para avançar o status (ou 0 para voltar): ");
        String id = scanner.nextLine().trim();
        if (id.equals("0") || id.isEmpty()) {
            return;
        }

        Pedido pedido = pedidoService.buscarPorId(id);
        if (pedido == null) {
            System.out.println("[ERRO] Pedido não encontrado!");
            return;
        }

        try {
            pedidoService.avancarStatus(pedido);
            System.out.println("[OK] Status do pedido " + pedido.getId()
                    + " atualizado para: " + pedido.getStatus());
        } catch (TransicaoStatusInvalidaException | IllegalStateException | IllegalArgumentException e) {
            System.out.println("[ERRO] " + e.getMessage());
        }
    }

    // Opção 8 - Autorizar Estorno de Pedido (Admin)
    public void autorizarEstornoPedido(Usuario admin) {
        pedidoService.carregarPedidos();
        List<Pedido> todosPedidos = pedidoService.getPedidos();

        System.out.println("\n==================================================");
        System.out.println("  AUTORIZAR ESTORNO DE PEDIDO (ADMIN)");
        System.out.println("==================================================");

        if (todosPedidos.isEmpty()) {
            System.out.println("  (Nenhum pedido cadastrado no sistema.)");
            return;
        }

        for (Pedido p : todosPedidos) {
            System.out.println("  " + p);
        }

        System.out.println("--------------------------------------------------");
        System.out.print("Digite o ID do pedido para autorizar estorno (ou 0 para voltar): ");
        String id = scanner.nextLine().trim();
        if (id.equals("0") || id.isEmpty()) {
            return;
        }

        Pedido pedido = pedidoService.buscarPorId(id);
        if (pedido == null) {
            System.out.println("[ERRO] Pedido não encontrado!");
            return;
        }

        try {
            pedidoService.autorizarEstorno(admin, pedido);
            System.out.println("[OK] Estorno autorizado! Pedido " + pedido.getId()
                    + " agora está " + pedido.getStatus() + ".");
        } catch (TransicaoStatusInvalidaException | IllegalStateException | IllegalArgumentException e) {
            System.out.println("[ERRO] " + e.getMessage());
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
