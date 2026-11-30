package br.com.ecommerce.testes;

import java.time.LocalDate;

import br.com.ecommerce.enums.UnidadeFederativa;
import br.com.ecommerce.model.Avaliacao;
import br.com.ecommerce.model.CupomDesconto;
import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.model.pagamento.PagamentoPix;
import br.com.ecommerce.model.pedido.Pedido;
import br.com.ecommerce.model.produto.ProdutoDigital;
import br.com.ecommerce.model.produto.ProdutoFisico;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.service.AvaliacaoService;
import br.com.ecommerce.service.CupomDescontoService;
import br.com.ecommerce.service.PedidoService;

public class TesteServices {

    public static void main(String[] args) {
        Usuario maria = new Usuario("CLI-1", "Maria", "maria@gmail.com", "123", "11122233344");
        Endereco end = new Endereco("59000-000", "Av. Central", "10", "Natal", UnidadeFederativa.RN);

        ProdutoFisico teclado = new ProdutoFisico("P1", "Teclado RGB", "Teclado mecânico", 300.0, 10, 0.8, 4, 40, 15);
        teclado.setAtivo(true);

        ProdutoDigital curso = new ProdutoDigital("P2", "Curso Java", "Java POO completo", 100.0, 50, "site.com/java", 500);
        curso.setAtivo(true);

        // --- CupomDescontoService ---
        System.out.println("-- Teste CupomDescontoService --");
        CupomDescontoService cupomService = new CupomDescontoService();
        CupomDesconto cupom = cupomService.buscarPorCodigo("BEMVINDO10");
        if (cupom == null) {
            cupom = cupomService.cadastrarCupom("BEMVINDO10", 10, LocalDate.now().plusDays(10), 50, 5);
        }
        System.out.println("Cupom encontrado: " + cupom.getCodigo() + " (" + cupom.getPercentualDesconto() + "%)");

        // --- PedidoService + Produtos Mais Vendidos ---
        System.out.println("\n-- Teste PedidoService --");
        PedidoService pedidoService = new PedidoService();

        maria.getCarrinho().adicionarItem(teclado, 1);
        maria.getCarrinho().adicionarItem(curso, 3);
        Pedido p1 = pedidoService.criarPedido(maria, end, maria.getCarrinho().getItens());
        maria.getCarrinho().limpar();

        p1.aplicarCupom(cupom);
        p1.confirmarPagamento(new PagamentoPix("loja@pix.com"));
        pedidoService.avancarStatus(p1);
        System.out.println("Pedido após avançar status: " + p1);
        System.out.println("Pedidos da Maria: " + pedidoService.listarPorUsuario(maria.getId()).size());

        System.out.println("Mais vendidos:");
        for (String linha : pedidoService.listarProdutosMaisVendidos()) {
            System.out.println("  " + linha);
        }

        // --- AvaliacaoService ---
        System.out.println("\n-- Teste AvaliacaoService --");
        AvaliacaoService avaliacaoService = new AvaliacaoService();
        Avaliacao a1 = avaliacaoService.cadastrarAvaliacao(5, "Produto excelente!", maria, teclado);
        Avaliacao a2 = avaliacaoService.cadastrarAvaliacao(4, "Muito bom!", maria, teclado);
        System.out.println(a1);
        System.out.println(a2);
        System.out.println("Média do teclado: " + avaliacaoService.calcularMediaProduto(teclado.getId()));

        try {
            avaliacaoService.cadastrarAvaliacao(6, "Nota inválida", maria, teclado);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro esperado: " + e.getMessage());
        }
    }
}
