package br.com.ecommerce.testes;

import java.util.Scanner;

import br.com.ecommerce.model.pagamento.Pagamento;
import br.com.ecommerce.model.pagamento.PagamentoPix;
import br.com.ecommerce.service.PagamentoService;

public class TestePagamento {
	
	public static void main(String[] args) {
		
		//======== TESTE DA FUNCIONALIDADE DE PAGAMENTO ===========
		
		PagamentoService ps = new PagamentoService();
		Scanner in = new Scanner(System.in);
	       
    	double valorCompra = 200;
    	
    	System.out.println("---- Teste de pagamento pix ----");
    	
    	System.out.println("Informe a chave de destino: ");
    	PagamentoPix pix = new PagamentoPix(in.nextLine());
    	
    	double valorPix = pix.calcularValorFinal(valorCompra);
    	
		if(pix.processar(valorPix)) {
    		ps.CadastrarPagamento(pix);	
		}
		
		System.out.println("\n---- teste da busca ------");
		System.out.println("Informe o id do pagamento: ");
		Pagamento busca = ps.buscarPagamentoPeloId(in.nextLine());
		System.out.println(busca);
	}
}
