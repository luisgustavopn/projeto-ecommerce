package br.com.ecommerce.testes;

import java.time.LocalDate;
import br.com.ecommerce.model.pagamento.Pagamento;
import br.com.ecommerce.model.pagamento.PagamentoBoleto;
import br.com.ecommerce.model.pagamento.PagamentoCartaoCredito;
import br.com.ecommerce.model.pagamento.PagamentoPix;

public class TestePagamento {
	
	public static void main(String[] args) {
		
		//======== TESTE DA FUNCIONALIDADE DE PAGAMENTO ===========
	       
    	double valorCompra = 200;
    	
    	System.out.println("-- Teste de pagamento pix --");
    	
    	Pagamento pix = new PagamentoPix("teste@gmail.com");
    	double valorPix = pix.calcularValorFinal(valorCompra);
    	pix.processar(valorPix);
    	
    	System.out.println("\n-- Teste de pagamento cartão de crédito --");
    	
        PagamentoCartaoCredito cartao = new PagamentoCartaoCredito( "1234567890123456", "João da Silva", 4 );
        cartao.setCv("123");
        cartao.setVencimento(LocalDate.now());
        
        double valorCartao = cartao.calcularValorFinal(valorCompra);
        cartao.processar(valorCartao);
        
        System.out.println("\n-- Teste de pagamento boleto --");
        
        Pagamento pagamentoBoleto = new PagamentoBoleto(LocalDate.now().plusDays(3));
        double valorBoleto =  pagamentoBoleto.calcularValorFinal(valorCompra);
        pagamentoBoleto.processar(valorBoleto);
	}
}
