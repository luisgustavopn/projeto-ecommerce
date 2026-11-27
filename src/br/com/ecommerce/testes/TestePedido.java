package br.com.ecommerce.testes;

import java.time.LocalDate;

import br.com.ecommerce.enums.UnidadeFederativa;
import br.com.ecommerce.exception.CupomInvalidoException;
import br.com.ecommerce.exception.EstoqueInsuficienteException;
import br.com.ecommerce.exception.TransicaoStatusInvalidaException;
import br.com.ecommerce.model.CupomDesconto;
import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.model.pagamento.Pagamento;
import br.com.ecommerce.model.pagamento.PagamentoPix;
import br.com.ecommerce.model.pedido.Carrinho;
import br.com.ecommerce.model.pedido.Pedido;
import br.com.ecommerce.model.produto.ProdutoDigital;
import br.com.ecommerce.model.produto.ProdutoFisico;
import br.com.ecommerce.model.usuario.Administrador;
import br.com.ecommerce.model.usuario.Cliente;

public class TestePedido {

    public static void main(String[] args) {

        // Criando cliente, endereço e produtos para teste
        Cliente cliente = new Cliente("1", "Maria Silva", "maria@gmail.com", "1234", "11122233344");
        Endereco endereco = new Endereco("59000-000", "Rua Central", "100", "São Paulo", UnidadeFederativa.SP);
        cliente.adicionarEndereco(endereco);

        ProdutoFisico notebook = new ProdutoFisico("P1", "Notebook", "Notebook 16GB", 3000.0, 5, 2.0, 3, 35, 25);
        notebook.setAtivo(true);

        ProdutoDigital ebook = new ProdutoDigital("P2", "Ebook Java", "Curso Java POO", 100.0, 10, "site.com/ebook", 20.0);
        ebook.setAtivo(true);

        // ======== TESTE DO CARRINHO E PEDIDO ===========
        System.out.println("-- Teste 1: Carrinho e criação do pedido --");
        Carrinho carrinho = cliente.getCarrinho();
        carrinho.adicionarItem(notebook, 1);
        carrinho.adicionarItem(ebook, 1);

        System.out.println("Subtotal carrinho: R$ " + carrinho.calcularSubtotal());

        Pedido pedido = new Pedido("PED-1", cliente, endereco, carrinho.getItens());
        carrinho.limpar();
        System.out.println(pedido);

        // ======== TESTE DE CUPOM ===========
        System.out.println("\n-- Teste 2: Aplicando cupom de desconto --");
        CupomDesconto cupom = new CupomDesconto("DESC10", 10, LocalDate.now().plusDays(5), 100, 2);
        pedido.aplicarCupom(cupom);
        System.out.println("Pedido com desconto: " + pedido);

        // ======== TESTE DE PAGAMENTO E TRANSICAO DE STATUS ===========
        System.out.println("\n-- Teste 3: Pagamento e mudança de status --");
        Pagamento pix = new PagamentoPix("loja@gmail.com");
        pedido.confirmarPagamento(pix);
        System.out.println("Status após pagamento: " + pedido.getStatus());
        System.out.println("Estoque notebook após compra: " + notebook.getEstoque());

        pedido.avancarParaSeparacao();
        System.out.println("Status: " + pedido.getStatus());

        pedido.despacharPedido();
        System.out.println("Status: " + pedido.getStatus());

        pedido.confirmarEntrega();
        System.out.println("Status final: " + pedido.getStatus());

        // ======== TESTE DE EXCECOES ===========
        System.out.println("\n-- Teste 4: Testando validações e exceções --");

        try {
            pedido.cancelarPedido();
        } catch (TransicaoStatusInvalidaException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        try {
            carrinho.adicionarItem(notebook, 50);
        } catch (EstoqueInsuficienteException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        try {
            CupomDesconto cupomVencido = new CupomDesconto("VENCIDO", 20, LocalDate.now().minusDays(2), 0, 5);
            carrinho.adicionarItem(ebook, 1);
            Pedido pedido2 = new Pedido("PED-2", cliente, endereco, carrinho.getItens());
            carrinho.limpar();
            pedido2.aplicarCupom(cupomVencido);
        } catch (CupomInvalidoException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        // ======== TESTE DE ESTORNO PELO ADMIN ===========
        System.out.println("\n-- Teste 5: Estorno pelo administrador --");
        Administrador admin = new Administrador("2", "Carlos", "admin@gmail.com", "admin", "99988877766", "M01", "Vendas");
        carrinho.adicionarItem(ebook, 1);
        Pedido pedido3 = new Pedido("PED-3", cliente, endereco, carrinho.getItens());
        carrinho.limpar();
        pedido3.confirmarPagamento(new PagamentoPix("loja@gmail.com"));
        admin.autorizarEstorno(pedido3);
        System.out.println("Status após estorno: " + pedido3.getStatus());
    }
}
