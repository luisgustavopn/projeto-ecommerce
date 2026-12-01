package br.com.ecommerce.view;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import br.com.ecommerce.enums.UnidadeFederativa;
import br.com.ecommerce.exception.CupomInvalidoException;
import br.com.ecommerce.exception.EstoqueInsuficienteException;
import br.com.ecommerce.exception.TransicaoStatusInvalidaException;
import br.com.ecommerce.model.Avaliacao;
import br.com.ecommerce.model.CupomDesconto;
import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.model.pagamento.Pagamento;
import br.com.ecommerce.model.pagamento.PagamentoBoleto;
import br.com.ecommerce.model.pagamento.PagamentoCartaoCredito;
import br.com.ecommerce.model.pagamento.PagamentoPix;
import br.com.ecommerce.model.pedido.ItemPedido;
import br.com.ecommerce.model.pedido.Pedido;
import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.produto.ProdutoDigital;
import br.com.ecommerce.model.produto.ProdutoFisico;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.service.AvaliacaoService;
import br.com.ecommerce.service.CarrinhoService;
import br.com.ecommerce.service.CupomDescontoService;
import br.com.ecommerce.service.PagamentoService;
import br.com.ecommerce.service.PedidoService;
import br.com.ecommerce.service.ProdutoDigitalService;
import br.com.ecommerce.service.ProdutoFisicoService;
import br.com.ecommerce.service.UsuarioService;

public class MenuPedido {

    private Scanner scanner;
    private PedidoService pedidoService;
    private CarrinhoService carrinhoService;
    private UsuarioService usuarioService;
    private ProdutoFisicoService produtoFisicoService;
    private ProdutoDigitalService produtoDigitalService;
    private CupomDescontoService cupomService;
    private PagamentoService pagamentoService;
    private AvaliacaoService avaliacaoService;
    private CupomDesconto cupomSelecionado;

    public MenuPedido(Scanner scanner, PedidoService pedidoService, CarrinhoService carrinhoService,
                      UsuarioService usuarioService, ProdutoFisicoService produtoFisicoService,
                      ProdutoDigitalService produtoDigitalService, CupomDescontoService cupomService,
                      PagamentoService pagamentoService, AvaliacaoService avaliacaoService) {
        this.scanner = scanner;
        this.pedidoService = pedidoService;
        this.carrinhoService = carrinhoService;
        this.usuarioService = usuarioService;
        this.produtoFisicoService = produtoFisicoService;
        this.produtoDigitalService = produtoDigitalService;
        this.cupomService = cupomService;
        this.pagamentoService = pagamentoService;
        this.avaliacaoService = avaliacaoService;
    }

    public void aplicarCupomNoCarrinho(Usuario usuario) {
        if (usuario.getCarrinho().getItens().isEmpty()) {
            System.out.println("\n[AVISO] Adicione itens ao carrinho antes de aplicar um cupom.");
            return;
        }

        System.out.println("\n--- APLICAR CUPOM DE DESCONTO ---");
        List<CupomDesconto> cupons = cupomService.getCupons();
        if (!cupons.isEmpty()) {
            System.out.println("Cupons disponíveis:");
            for (CupomDesconto c : cupons) {
                System.out.println("  - " + c.getCodigo() + " (" + c.getPercentualDesconto()
                        + "% OFF | Mínimo: R$ " + c.getValorMinimoPedido() + ")");
            }
        }

        System.out.print("Digite o código do cupom (ou 0 para cancelar): ");
        String codigo = scanner.nextLine().trim();
        if (codigo.equals("0") || codigo.isEmpty()) {
            return;
        }

        CupomDesconto cupom = cupomService.buscarPorCodigo(codigo);
        if (cupom == null) {
            System.out.println("[ERRO] Cupom não encontrado!");
            return;
        }

        double subtotal = usuario.getCarrinho().calcularSubtotal();
        if (!cupom.isValido(subtotal)) {
            System.out.println("[ERRO] Cupom inválido, expirado ou abaixo do valor mínimo (R$ "
                    + cupom.getValorMinimoPedido() + ").");
            return;
        }

        this.cupomSelecionado = cupom;
        double descontoPrevisto = subtotal * (cupom.getPercentualDesconto() / 100.0);
        System.out.println("[OK] Cupom " + cupom.getCodigo() + " selecionado! Desconto previsto: R$ "
                + descontoPrevisto + " (será aplicado ao finalizar a compra).");
    }

    public void finalizarCompra(Usuario usuario) {
        List<ItemPedido> itens = usuario.getCarrinho().getItens();
        if (itens == null || itens.isEmpty()) {
            System.out.println("\n[AVISO] Seu carrinho está vazio!");
            return;
        }

        System.out.println("\n==================================================");
        System.out.println("  FINALIZAR COMPRA");
        System.out.println("==================================================");

        boolean temProdutoFisico = false;
        for (ItemPedido item : itens) {
            if (!item.getProduto().isEntregaImediata()) {
                temProdutoFisico = true;
                break;
            }
        }

        Endereco enderecoEntrega = null;
        if (temProdutoFisico) {
            enderecoEntrega = selecionarOuCadastrarEndereco(usuario);
            if (enderecoEntrega == null) {
                return;
            }
        } else {
            System.out.println("Pedido somente digital: frete grátis e entrega imediata!");
        }

        Pedido pedido;
        try {
            String idPedido = pedidoService.gerarNovoId();
            pedido = new Pedido(idPedido, usuario, enderecoEntrega, itens);
        } catch (IllegalArgumentException e) {
            System.out.println("[ERRO] " + e.getMessage());
            return;
        }

        if (cupomSelecionado != null) {
            try {
                pedido.aplicarCupom(cupomSelecionado);
                System.out.println("[OK] Cupom " + cupomSelecionado.getCodigo()
                        + " aplicado! Desconto: R$ " + pedido.getValorDesconto());
            } catch (CupomInvalidoException | TransicaoStatusInvalidaException e) {
                System.out.println("[AVISO] Não foi possível aplicar o cupom: " + e.getMessage());
            }
            cupomSelecionado = null;
        }

        // Pontos de fidelidade
        if (usuario.getPontosFidelidades() > 0 && pedido.getValorTotal() > 0) {
            System.out.println("\nVocê tem " + usuario.getPontosFidelidades()
                    + " pontos de fidelidade (R$ 1,00 de desconto por ponto).");
            System.out.print("Quantos pontos deseja usar? (0 para não usar): ");
            int pontos = lerInteiro();
            if (pontos > 0) {
                try {
                    pedido.aplicarPontosFidelidade(pontos);
                    System.out.println("[OK] " + pontos + " pontos aplicados!");
                } catch (IllegalArgumentException | TransicaoStatusInvalidaException e) {
                    System.out.println("[AVISO] " + e.getMessage());
                }
            }
        }

        System.out.println("\n--- RESUMO DO PEDIDO ---");
        System.out.println(pedido);

        Pagamento pagamento = escolherPagamento();
        if (pagamento == null) {
            if (pedido.getPontosUsados() > 0) {
                usuario.adicionarPontosFidelidade(pedido.getPontosUsados());
            }
            System.out.println("Compra cancelada.");
            return;
        }

        try {
            pedido.confirmarPagamento(pagamento);
            pagamentoService.CadastrarPagamento(pagamento);
            pedidoService.salvarPedido(pedido);
            usuarioService.atualizarUsuarioNoArquivo(usuario);
            atualizarEstoqueNosArquivos(pedido);
            if (pedido.getCupom() != null) {
                cupomService.atualizarCupomNoArquivo(pedido.getCupom());
            }

            usuario.getCarrinho().limpar();
            carrinhoService.editarCarrinho(usuario.getCarrinho());

            System.out.println("\n[OK] Compra finalizada com sucesso!");
            System.out.println("ID do Pedido: " + pedido.getId() + " | Status: " + pedido.getStatus());
            System.out.println("Valor final pago: R$ " + pedido.getValorTotal());
            System.out.println("Pontos de fidelidade ganhos: " + pedido.getPontosGerados()
                    + " (Saldo atual: " + usuario.getPontosFidelidades() + " pts)");
        } catch (EstoqueInsuficienteException | TransicaoStatusInvalidaException
                 | IllegalArgumentException | IllegalStateException e) {
            if (pedido.getPontosUsados() > 0) {
                usuario.adicionarPontosFidelidade(pedido.getPontosUsados());
            }
            System.out.println("\n[ERRO AO FINALIZAR COMPRA] " + e.getMessage());
        }
    }

    private Endereco selecionarOuCadastrarEndereco(Usuario usuario) {
        List<Endereco> enderecos = usuario.getEnderecos();

        if (!enderecos.isEmpty()) {
            System.out.println("\nSelecione o endereço de entrega:");
            for (int i = 0; i < enderecos.size(); i++) {
                System.out.println((i + 1) + " - " + enderecos.get(i));
            }
            System.out.println("0 - Informar novo endereço");
            System.out.print("Opção: ");
            int op = lerInteiro();
            if (op >= 1 && op <= enderecos.size()) {
                return enderecos.get(op - 1);
            }
        }

        System.out.println("\n--- ENDEREÇO DE ENTREGA ---");
        System.out.print("CEP: ");
        String cep = scanner.nextLine();
        System.out.print("Logradouro: ");
        String logradouro = scanner.nextLine();
        System.out.print("Número: ");
        String numero = scanner.nextLine();
        System.out.print("Cidade: ");
        String cidade = scanner.nextLine();

        UnidadeFederativa uf = null;
        while (uf == null) {
            System.out.print("UF (ex: RN, SP): ");
            try {
                uf = UnidadeFederativa.valueOf(scanner.nextLine().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("[AVISO] Sigla de UF inválida! Tente novamente.");
            }
        }

        Endereco novo = new Endereco(cep, logradouro, numero, cidade, uf);
        usuario.adicionarEndereco(novo);
        return novo;
    }

    private Pagamento escolherPagamento() {
        System.out.println("\n--- FORMA DE PAGAMENTO ---");
        System.out.println("1 - Pix");
        System.out.println("2 - Cartão de Crédito (até 12x; juros acima de 3x)");
        System.out.println("3 - Boleto Bancário");
        System.out.println("0 - Cancelar compra");
        System.out.print("Escolha uma opção: ");

        int opcao = lerInteiro();
        switch (opcao) {
            case 1:
                System.out.print("Informe a chave Pix: ");
                String chave = scanner.nextLine().trim();
                return new PagamentoPix(chave);
            case 2:
                System.out.print("Número do cartão: ");
                String numero = scanner.nextLine().trim();
                System.out.print("Nome do titular: ");
                String titular = scanner.nextLine().trim();
                System.out.print("CVV: ");
                String cv = scanner.nextLine().trim();
                System.out.print("Número de parcelas (1 a 12): ");
                int parcelas = lerInteiro();
                PagamentoCartaoCredito cartao = new PagamentoCartaoCredito(numero, titular, parcelas);
                cartao.setCv(cv);
                cartao.setVencimento(LocalDate.now().plusYears(2));
                return cartao;
            case 3:
                return new PagamentoBoleto(LocalDate.now().plusDays(3));
            default:
                return null;
        }
    }

    public void exibirMeusPedidos(Usuario usuario) {
        int opcao = -1;
        while (opcao != 0) {
            pedidoService.carregarPedidos();
            List<Pedido> meusPedidos = pedidoService.listarPorUsuario(usuario.getId());

            System.out.println("\n==================================================");
            System.out.println("  MEUS PEDIDOS E AVALIAÇÕES");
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
            System.out.println("2 - Minhas avaliações feitas");
            System.out.println("3 - Avaliar um produto comprado");
            System.out.println("0 - Voltar ao Menu Principal");
            System.out.println("--------------------------------------------------");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1:
                    cancelarMeuPedido(usuario);
                    break;
                case 2:
                    exibirMinhasAvaliacoes(usuario);
                    break;
                case 3:
                    avaliarProdutoComprado(usuario);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("[AVISO] Opção inválida!");
            }
        }
    }

    private void exibirMinhasAvaliacoes(Usuario usuario) {
        avaliacaoService.carregarAvaliacoes();
        List<Avaliacao> minhas = avaliacaoService.listarPorUsuario(usuario.getId());

        System.out.println("\n==================================================");
        System.out.println("  MINHAS AVALIAÇÕES");
        System.out.println("==================================================");

        if (minhas.isEmpty()) {
            System.out.println("  (Você ainda não avaliou nenhum produto.)");
            return;
        }

        for (Avaliacao a : minhas) {
            System.out.println("  Produto: " + a.getProduto().getNome()
                    + " (ID: " + a.getProduto().getId() + ")");
            System.out.println("  Nota: " + a.getNota() + "/5 | Data: " + a.getDataAvaliacao());
            System.out.println("  Comentário: " + a.getComentario());
            System.out.println("  ----------------------------------------------");
        }
    }

    private void avaliarProdutoComprado(Usuario usuario) {
        System.out.print("\nDigite o ID do produto que deseja avaliar (ou 0 para voltar): ");
        String idProduto = scanner.nextLine().trim();
        if (idProduto.equals("0") || idProduto.isEmpty()) {
            return;
        }

        Produto produto = null;
        for (Pedido p : pedidoService.listarPorUsuario(usuario.getId())) {
            for (ItemPedido item : p.getItens()) {
                if (item.getProduto().getId().equals(idProduto)) {
                    produto = item.getProduto();
                    break;
                }
            }
            if (produto != null) {
                break;
            }
        }

        if (produto == null) {
            System.out.println("[ERRO] Produto não encontrado nos seus pedidos!");
            return;
        }

        System.out.print("Nota (1 a 5): ");
        int nota = lerInteiro();
        System.out.print("Comentário: ");
        String comentario = scanner.nextLine().trim();

        try {
            avaliacaoService.cadastrarAvaliacao(nota, comentario, usuario, produto);
            System.out.println("[OK] Avaliação registrada com sucesso!");
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println("[ERRO] " + e.getMessage());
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
            usuarioService.atualizarUsuarioNoArquivo(pedido.getUsuario());
            atualizarEstoqueNosArquivos(pedido);
            System.out.println("[OK] Pedido " + pedido.getId() + " cancelado com sucesso!");
        } catch (TransicaoStatusInvalidaException | IllegalArgumentException e) {
            System.out.println("[ERRO] " + e.getMessage());
        }
    }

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
            usuarioService.atualizarUsuarioNoArquivo(pedido.getUsuario());
            atualizarEstoqueNosArquivos(pedido);
            System.out.println("[OK] Estorno autorizado! Pedido " + pedido.getId()
                    + " agora está " + pedido.getStatus() + ".");
        } catch (TransicaoStatusInvalidaException | IllegalStateException | IllegalArgumentException e) {
            System.out.println("[ERRO] " + e.getMessage());
        }
    }

    private void atualizarEstoqueNosArquivos(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            Produto p = item.getProduto();
            if (p instanceof ProdutoFisico) {
                produtoFisicoService.atualizarProdutoNoArquivo((ProdutoFisico) p);
            } else if (p instanceof ProdutoDigital) {
                produtoDigitalService.atualizarProdutoNoArquivo((ProdutoDigital) p);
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
