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
import br.com.ecommerce.model.usuario.Usuario;

public class TestePedido {

    public static void main(String[] args) {

        Usuario cliente = new Usuario("CLI-1", "Maria Silva", "maria@gmail.com", "1234", "11122233344");
        Endereco endereco = new Endereco("59000-000", "Rua Central", "100", "São Paulo", UnidadeFederativa.SP);
        cliente.adicionarEndereco(endereco);

        Usuario admin = new Usuario("ADM-1", "Carlos", "admin@gmail.com", "admin", "99988877766");
        admin.setMatricula("M01");
        admin.setSetor("Vendas");
        admin.adicionarPermissao("AUTORIZAR_ESTORNO");

        ProdutoFisico notebook = new ProdutoFisico("P1", "Notebook", "Notebook 16GB", 3000.0, 5, 2.0, 3, 35, 25);
        notebook.setAtivo(true);

        ProdutoDigital ebook = new ProdutoDigital("P2", "Ebook Java", "Curso Java POO", 100.0, 10, "site.com/ebook", 20.0);
        ebook.setAtivo(true);

        // ======== TESTE 1: PEDIDO FISICO + CUPOM + GANHO DE PONTOS ===========
        System.out.println("-- Teste 1: Pedido físico + cupom + pontos --");
        Carrinho carrinho = cliente.getCarrinho();
        carrinho.adicionarItem(notebook, 1);

        Pedido pedido1 = new Pedido("PED-1", cliente, endereco, carrinho.getItens());
        carrinho.limpar();

        CupomDesconto cupom = new CupomDesconto("DESC10", 10, LocalDate.now().plusDays(5), 100, 2);
        pedido1.aplicarCupom(cupom);
        System.out.println(pedido1);

        Pagamento pix = new PagamentoPix("loja@gmail.com");
        pedido1.confirmarPagamento(pix);
        System.out.println("Pontos ganhos: " + pedido1.getPontosGerados() + " | Saldo cliente: " + cliente.getPontosFidelidades());

        pedido1.avancarParaSeparacao();
        pedido1.despacharPedido();
        pedido1.confirmarEntrega();
        System.out.println("Status final pedido 1: " + pedido1.getStatus());
        System.out.println("Linha txt Pedido: " + pedido1.formatarLinhaArquivo());
        System.out.println("Linha txt Cupom:  " + cupom.formatarLinhaArquivo());

        // ======== TESTE 2: REGRA DE PONTOS DE FIDELIDADE + PEDIDO DIGITAL ===========
        System.out.println("\n-- Teste 2: Resgate de pontos + pedido somente digital --");
        Usuario joao = new Usuario("CLI-2", "João", "joao@gmail.com", "1234", "22233344455");
        joao.adicionarPontosFidelidade(10); // 10 pontos = R$ 10,00 de desconto

        joao.getCarrinho().adicionarItem(ebook, 1); // R$ 100,00
        Pedido pedidoDigital = new Pedido("PED-2", joao, null, joao.getCarrinho().getItens());
        joao.getCarrinho().limpar();

        pedidoDigital.aplicarPontosFidelidade(10); // Desconto de R$ 10 -> total R$ 90
        System.out.println("Após usar 10 pontos: " + pedidoDigital);

        pedidoDigital.confirmarPagamento(new PagamentoPix("loja@gmail.com"));
        // Como pagou R$ 90 efetivos, ganha 9 pontos (e não 10)
        System.out.println("Pontos ganhos sobre R$ 90: " + pedidoDigital.getPontosGerados()
                + " | Novo saldo João: " + joao.getPontosFidelidades());

        try {
            pedidoDigital.avancarParaSeparacao();
        } catch (TransicaoStatusInvalidaException e) {
            System.out.println("Erro esperado (digital pula separação): " + e.getMessage());
        }

        pedidoDigital.confirmarEntrega();
        System.out.println("Status pedido digital: " + pedidoDigital.getStatus() + " | Chave: " + ebook.getChaveLicenca());

        // ======== TESTE 3: EXCECOES ===========
        System.out.println("\n-- Teste 3: Exceções --");
        try {
            pedido1.cancelarPedido();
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
            Pedido pedidoErro = new Pedido("PED-3", cliente, null, carrinho.getItens());
            carrinho.limpar();
            pedidoErro.aplicarCupom(cupomVencido);
        } catch (CupomInvalidoException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }

        // ======== TESTE 4: ESTORNO PELO ADMIN (DEVOLVE PONTOS) ===========
        System.out.println("\n-- Teste 4: Estorno pelo admin --");
        int saldoAntes = joao.getPontosFidelidades();
        joao.getCarrinho().adicionarItem(ebook, 1);
        Pedido pedidoCancelado = new Pedido("PED-4", joao, null, joao.getCarrinho().getItens());
        joao.getCarrinho().limpar();
        pedidoCancelado.aplicarPontosFidelidade(5);
        pedidoCancelado.confirmarPagamento(new PagamentoPix("loja@gmail.com"));

        admin.autorizarEstorno(pedidoCancelado);
        System.out.println("Status após estorno: " + pedidoCancelado.getStatus()
                + " | Saldo João antes: " + saldoAntes + " | Depois do estorno: " + joao.getPontosFidelidades());
    }
}
