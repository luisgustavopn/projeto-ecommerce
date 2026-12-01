package br.com.ecommerce.view;

import java.util.List;
import java.util.Scanner;

import br.com.ecommerce.enums.UnidadeFederativa;
import br.com.ecommerce.exception.AcessoNegadoException;
import br.com.ecommerce.exception.AutenticacaoInvalidaException;
import br.com.ecommerce.model.Avaliacao;
import br.com.ecommerce.model.pedido.ItemPedido;
import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.produto.ProdutoDigital;
import br.com.ecommerce.model.produto.ProdutoFisico;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.service.*;

public class MenuPrincipal {

    private Scanner scanner;
    private UsuarioService usuarioService;
    private MenuUsuario menuUsuario;
    private MenuPedido menuPedido;
    private PedidoService pedidoService = new PedidoService();
    private AvaliacaoService avaliacaoService;
    private ProdutoFisicoService produtoFisicoService = new ProdutoFisicoService();
    private ProdutoDigitalService produtoDigitalService = new ProdutoDigitalService();
    private ProdutoService produtoService = new ProdutoService();
    private ItemPedidoService itemPedidoService = new ItemPedidoService();
    private CarrinhoService carrinhoService = new CarrinhoService();

    public MenuPrincipal() {
        this.scanner = new Scanner(System.in);
        this.usuarioService = new UsuarioService();
        this.avaliacaoService = new AvaliacaoService(this.pedidoService, this.usuarioService);
        this.menuUsuario = new MenuUsuario(scanner);
        this.menuPedido = new MenuPedido(scanner, this.pedidoService, this.carrinhoService,
                this.usuarioService, this.produtoFisicoService, this.produtoDigitalService);
    }

    // Construtor extra caso o Job do Wermesson crie o AuthService no Main e passe para cá
    public MenuPrincipal(UsuarioService usuarioService) {
        this.scanner = new Scanner(System.in);
        this.usuarioService = usuarioService;
        this.avaliacaoService = new AvaliacaoService(this.pedidoService, this.usuarioService);
        this.menuUsuario = new MenuUsuario(scanner);
        this.menuPedido = new MenuPedido(scanner, this.pedidoService, this.carrinhoService,
                this.usuarioService, this.produtoFisicoService, this.produtoDigitalService);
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
            Usuario usuarioLogado = usuarioService.autenticar(email, senha);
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
            Usuario novo = usuarioService.cadastrarCliente(nome, email, senha, cpf);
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
            System.out.println("==================================================\n");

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
                System.out.println("5 - Gerenciar Produto");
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
                        usuarioService.validarPermissao(usuario, "COMPRAR_PRODUTO");
                        explorarCatalogo(usuario);
                        break;
                    case 2:
                        usuarioService.validarPermissao(usuario, "GERENCIAR_CARRINHO");
                        gerenciarCarrinho(usuario);
                        break;
                    case 3:
                        usuarioService.validarPermissao(usuario, "COMPRAR_PRODUTO");
                        menuPedido.exibirMeusPedidos(usuario);
                        break;
                    case 4:
                        menuUsuario.exibirPerfil(usuario);
                        break;
                    case 5:
                        usuarioService.validarPermissao(usuario, "CADASTRAR_PRODUTO");
                        gerenciarProduto(usuario);
                        break;
                    case 6:
                        usuarioService.validarPermissao(usuario, "GERENCIAR_ESTOQUE");
                        System.out.println("[EM BREVE] Integração com Controle de Estoque...");
                        break;
                    case 7:
                        usuarioService.validarPermissao(usuario, "AVANCAR_STATUS_PEDIDO");
                        menuPedido.avancarStatusPedidos();
                        break;
                    case 8:
                        usuarioService.validarPermissao(usuario, "AUTORIZAR_ESTORNO");
                        menuPedido.autorizarEstornoPedido(usuario);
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
    
    private void gerenciarCarrinho(Usuario usuarioLogado) {
    	
    	int opcao = -1;
    	
    	while(opcao != 0) {
    		System.out.println("\n===========================================");
    		System.out.println("		MEU CARRINHO");
    		System.out.println("===========================================");
    		
    		if(usuarioLogado.getCarrinho().getItens().size() > 0  && usuarioLogado.getCarrinho().getItens() != null) {
    			System.out.println("\nProdutos Adicionados ao carrinho:");
    			for(ItemPedido i: usuarioLogado.getCarrinho().getItens()) {
    				System.out.println(i);
    				System.out.println("Subtotal:" + i.calcularSubtotal() + "\n");
    			}
    			
    			System.out.println("-------------------------------------------------");
    			System.out.println("\nTOTAL: " + usuarioLogado.getCarrinho().calcularSubtotal());
    			System.out.println("=================================================");
    			
    		} else {
    			System.out.println("\nNenhum Item foi adicionado ao carrinho!");
    		}
    		
    		
    		System.out.println("\n1 - Adicionar um produto");
    		System.out.println("2 - Remover Produto");
    		System.out.println("3 - Aplicar Cupom de desconto");
    		System.out.println("4 - Esvaziar Carrinho");
    		System.out.println("5 - Finalizar Compra");
    		System.out.println("0 - Voltar ao menu principal");
    		
    		
    		System.out.println("\nEscolha uma opção: ");
    		opcao = lerInteiro();
    		
			switch (opcao) {
				case 1:
					adicionarProdutoAoCarrinho(usuarioLogado);
					break;
				case 2:
					removerProdutoDoCarrinho(usuarioLogado);
					break;
				case 3:
					menuPedido.aplicarCupomNoCarrinho(usuarioLogado);
					break;
				case 4:
					System.out.println("Em breve");
					break;
				case 5:
					menuPedido.finalizarCompra(usuarioLogado);
					break;
			}
    	}
    	
    	
    }
    
    private void adicionarProdutoAoCarrinho(Usuario usuarioLogado) {
    	
    	System.out.println("\n---------- PRODUTOS DISPONÍVEIS ----------\n");
    	exibirCatalogoDeProdutosDigitais();
    	exibirCatalogoDeProdutosFisicos();
    	
    	Produto p = null;
    	
    	while(p == null) {
    		System.out.println("\nDigite o id do produto que deseja adicionar: ");
    		 p = produtoService.buscarProdutoPeloId(scanner.nextLine());    
    		 
    		 if(p == null) {
    			 throw new IllegalArgumentException("Por favor, Selecione um produto na lista");
    		 }
    	}
    	
		System.out.println("Digite a quantidade que deseja adicionar: ");
		int qtd = scanner.nextInt();

		usuarioLogado.getCarrinho().adicionarItem(p, qtd);
		
		for(ItemPedido item: usuarioLogado.getCarrinho().getItens()) {
			if(item.getId() == null) {
				itemPedidoService.salvarItemPedido(item);
				int indice = usuarioLogado.getCarrinho().getItens().indexOf(item);
				usuarioLogado.getCarrinho().getItens().set(indice, item);
				
			} else if(item.getProduto().getId().equals(p.getId())) {
				itemPedidoService.editarItemPedido(item);
			}
		}
		
		carrinhoService.editarCarrinho(usuarioLogado.getCarrinho());
		
		System.out.println("O produto " + p.getNome() + " foi adicionado ao carrinho!");
    	
    }
    
    public void removerProdutoDoCarrinho(Usuario usuarioLogado) {
    	
    	if(usuarioLogado.getCarrinho().getItens().size() > 0  && usuarioLogado.getCarrinho().getItens() != null) {
			System.out.println("\nProdutos Adicionados ao carrinho:");
			for(ItemPedido i: usuarioLogado.getCarrinho().getItens()) {
				System.out.println(i + "\n");
			}
		} else {
			System.out.println("\nNenhum Item foi adicionado ao carrinho!");
		}
    	
    	System.out.println("Digite o id do Item que deseja remover");
    	ItemPedido i = itemPedidoService.buscarItemPedidoPeloId(scanner.nextLine());
    	
    	usuarioLogado.getCarrinho().removerItem(i.getProduto().getId());
    	itemPedidoService.removerItemPedido(i);
    	carrinhoService.editarCarrinho(usuarioLogado.getCarrinho());
    	
    	System.out.println("O item do produto foi removido do seu carrinho!");
    	
    }

    private void gerenciarProduto(Usuario usuario){
        int opcao = -1;
        while(opcao != 0){
            System.out.println("Digite 1 para cadastrar um produto digital");
            System.out.println("Digite 2 para editar um produto digital");
            System.out.println("Digite 3 para excluir um produto digital");
            System.out.println("Digite 4 para cadastrar um produto fisico");
            System.out.println("Digite 5 para editar um produto fisico");
            System.out.println("Digite 6 para excluir um produto fisico");
            opcao = lerInteiro();
            switch (opcao){
                case 1:
                    cadastrarProdutoDigital();
                    break;
                case 2:
                    editarProdutoDigital();
                    break;
                case 3:
                    excluirProdutoDigital();
                    break;
                case 4:
                    cadastrarProdutoFisico();
                    break;
                case 5:
                    editarProdutoFisico();
                    break;
                case 6:
                    excluirProdutoFisico();
                    break;
                default:
                    System.out.println("[AVISO] Opção inválida!");
            }
        }

        exibirMenuLogado(usuario);
    }

    private void excluirProduto(){

    }

    private void exibirCatalogoDeProdutosDigitais(){
        System.out.println("PRODUTOS DIGITAIS\n");
        List<ProdutoDigital> produtosDigitais = produtoDigitalService.carregarProdutosDigitais();
        for(ProdutoDigital pd : produtosDigitais){
            System.out.println("Id: " + pd.getId());
            System.out.println(pd.getNome());
            System.out.println(pd.getDescricao());
            System.out.println("R$" + pd.getPrecoBase() + "\n");
        }
    }

    private void cadastrarProdutoDigital(){
        System.out.println("------ CADASTRO DE PRODUTO DIGITAL ------\n");

        System.out.print("Informe o nome do produto: ");
        String nome = scanner.nextLine();
        System.out.print("Informe uma descrição para o produto: ");
        String descricao = scanner.nextLine();
        System.out.print("Informe um preço base para o produto: ");
        double precoBase = Double.parseDouble(scanner.nextLine());
        System.out.print("Informe a url para download: ");
        String urlDownload = scanner.nextLine();
        System.out.print("Informe o tamanho do arquivo em MB: ");
        double tamanhoMb = Double.parseDouble(scanner.nextLine());

        ProdutoDigital produtoDigital = produtoDigitalService.cadastrarProdutoDigital(nome, descricao, precoBase, urlDownload, tamanhoMb);

        System.out.println("Produto digital cadastrado com sucesso!:\n");
        System.out.println(produtoDigital.getId() + ";" +
                produtoDigital.getNome() + ";" +
                produtoDigital.getDescricao() + ";" +
                produtoDigital.getPrecoBase() + ";" +
                produtoDigital.getUrlDownload() + ";" +
                produtoDigital.getTamanhoMb());
    }

    private void editarProdutoDigital(){
        System.out.println("------ EDIÇÃO DE PRODUTO DIGITAL ------\n");

        ProdutoDigital produtoDigitalEscolhido;
        while(true){
            System.out.println("Informe qual o id do produto digital que você quer editar");
            String idProdDigitalEscolhido = scanner.nextLine();

            produtoDigitalService.carregarProdutosDigitais();

            produtoDigitalEscolhido = produtoDigitalService.buscarProdutoDigitalPeloId(idProdDigitalEscolhido);
            if(produtoDigitalEscolhido != null){
                break;
            }else{
                System.out.println("Id de produto digital não encontrado! Tente novamente.");
            }
        }

        System.out.print("Informe o novo nome do produto: ");
        String novoNome = scanner.nextLine();
        System.out.print("Informe uma nova descrição para o produto: ");
        String novaDescricao = scanner.nextLine();
        System.out.print("Informe um novo preço base para o produto: ");
        double novoPrecoBase = Double.parseDouble(scanner.nextLine());
        System.out.print("Informe a nova url para download: ");
        String novaUrlDownload = scanner.nextLine();
        System.out.print("Informe o novo tamanho do arquivo em MB: ");
        double novoTamanhoMb = Double.parseDouble(scanner.nextLine());

        //produtoDigitalService.editarProdutoDigital(produtoDigitalEditado);

        System.out.println("Produto digital editado com sucesso! Novos dados:\n");
        System.out.println(produtoDigitalEscolhido.getId() + ";" +
                produtoDigitalEscolhido.getNome() + ";" +
                produtoDigitalEscolhido.getDescricao() + ";" +
                produtoDigitalEscolhido.getPrecoBase() + ";" +
                produtoDigitalEscolhido.getUrlDownload() + ";" +
                produtoDigitalEscolhido.getTamanhoMb());
    }

    private void excluirProdutoDigital(){
        System.out.println("------ EXCLUSÃO DE PRODUTO DIGITAL ------\n");

        ProdutoDigital produtoDigitalEscolhido;
        while(true){
            System.out.println("Informe qual o id do produto digital que você quer excluir");
            String idProdDigitalEscolhido = scanner.nextLine();

            produtoDigitalService.carregarProdutosDigitais();

            produtoDigitalEscolhido = produtoDigitalService.buscarProdutoDigitalPeloId(idProdDigitalEscolhido);
            if(produtoDigitalEscolhido != null){
                break;
            }else{
                System.out.println("Id de produto digital não encontrado! Tente novamente.");
            }
        }

        produtoDigitalService.excluirProdutoDigital(produtoDigitalEscolhido.getId());

        System.out.println("Produto digital excluído com sucesso!");
    }

    private void exibirCatalogoDeProdutosFisicos(){
        System.out.println("PRODUTOS FÍSICOS\n");

        List<ProdutoFisico> produtosFisicos = produtoFisicoService.carregarProdutosFisicos();
        for(ProdutoFisico pf : produtosFisicos){
            if(pf.getEstoque() > 0){
                System.out.println("Id: " + pf.getId());
                System.out.println(pf.getNome());
                System.out.println(pf.getDescricao());
                System.out.println("R$" + pf.getPrecoBase());
                System.out.println(pf.getEstoque() + " unidade(s) disponível(eis) em estoque\n");
            }
        }
    }

    private void cadastrarProdutoFisico(){
        System.out.println("------ CADASTRO DE PRODUTO FISICO ------\n");

        System.out.print("Informe o nome do produto: ");
        String nome = scanner.nextLine();
        System.out.print("Informe uma descrição para o produto: ");
        String descricao = scanner.nextLine();
        System.out.print("Informe um preço base para o produto: ");
        double precoBase = Double.parseDouble(scanner.nextLine());
        System.out.print("Informe a quantidade de itens desse produto no estoque: ");
        int estoque = Integer.parseInt(scanner.nextLine());System.out.print("Informe o peso do produto em kg: ");
        double pesoKg = Double.parseDouble(scanner.nextLine());
        System.out.print("Informe a altura do produto em cm: ");
        double alturaCm = Double.parseDouble(scanner.nextLine());
        System.out.print("Informe a largura do produto em cm: ");
        double larguraCm = Double.parseDouble(scanner.nextLine());
        System.out.print("Informe a profundidade do produto em cm: ");
        double profundidadeCm = Double.parseDouble(scanner.nextLine());

        ProdutoFisico produtoFisico = produtoFisicoService.cadastrarProdutoFisico(nome, descricao, precoBase, estoque, pesoKg, alturaCm, larguraCm, profundidadeCm);

        System.out.println("Produto físico cadastrado com sucesso!:\n");
        System.out.println(produtoFisico.getId() + ";" +
                produtoFisico.getNome() + ";" +
                produtoFisico.getDescricao() + ";" +
                produtoFisico.getPrecoBase() + ";" +
                produtoFisico.getEstoque() + ";" +
                produtoFisico.getPesoKg() + ";" +
                produtoFisico.getAlturaCm() + ";" +
                produtoFisico.getLarguraCm() + ";" +
                produtoFisico.getProfundidadeCm());
    }

    private void explorarCatalogo(Usuario usuario) {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n---------- PRODUTOS DISPONÍVEIS ----------\n");
            exibirCatalogoDeProdutosDigitais();
            exibirCatalogoDeProdutosFisicos();

            System.out.println("--------------------------------------------------");
            System.out.println("1 - Avaliar um Produto");
            System.out.println("2 - Ver Avaliações de um Produto");
            System.out.println("0 - Voltar ao Menu Principal");
            System.out.println("--------------------------------------------------");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1:
                    avaliarProduto(usuario);
                    break;
                case 2:
                    visualizarAvaliacoesProduto();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("[AVISO] Opção inválida!");
            }
        }
    }

    private void avaliarProduto(Usuario usuario) {
        try {
            usuarioService.validarPermissao(usuario, "AVALIAR_PRODUTO");

            System.out.print("\nDigite o ID do produto que deseja avaliar: ");
            String produtoId = scanner.nextLine();
            Produto produto = produtoService.buscarProdutoPeloId(produtoId);

            if (produto == null) {
                System.out.println("[ERRO] Produto não encontrado com o ID informado.");
                return;
            }

            System.out.print("Digite uma nota de 1 a 5: ");
            int nota = lerInteiro();

            System.out.print("Digite seu comentário: ");
            String comentario = scanner.nextLine();

            Avaliacao avaliacao = avaliacaoService.cadastrarAvaliacao(nota, comentario, usuario, produto);
            System.out.println("\n[OK] Avaliação (" + avaliacao.getId() + ") registrada com sucesso para " + produto.getNome() + "!");
        } catch (AcessoNegadoException e) {
            System.out.println("\n[ACESSO NEGADO] " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        }
    }

    private void visualizarAvaliacoesProduto() {
        System.out.print("\nDigite o ID do produto para ver as avaliações: ");
        String produtoId = scanner.nextLine();
        Produto produto = produtoService.buscarProdutoPeloId(produtoId);

        if (produto == null) {
            System.out.println("[ERRO] Produto não encontrado.");
            return;
        }

        List<Avaliacao> lista = avaliacaoService.listarPorProduto(produtoId);
        System.out.println("\n--- AVALIAÇÕES DE: " + produto.getNome() + " ---");
        if (lista.isEmpty()) {
            System.out.println("Este produto ainda não possui avaliações.");
        } else {
            double media = avaliacaoService.calcularMediaProduto(produtoId);
            System.out.printf("Média Geral: %.1f / 5.0 (%d avaliação(ões))\n\n", media, lista.size());
            for (Avaliacao a : lista) {
                System.out.println(a);
            }
        }
    }

    private void editarProdutoFisico(){

    }

    private void excluirProdutoFisico(){

    }

    private int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}