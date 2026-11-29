package br.com.ecommerce.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.ecommerce.model.pagamento.Pagamento;
import br.com.ecommerce.model.pagamento.PagamentoBoleto;
import br.com.ecommerce.model.pagamento.PagamentoCartaoCredito;
import br.com.ecommerce.model.pagamento.PagamentoPix;
import br.com.ecommerce.util.PersistenciaUtil;

public class PagamentoService {
	
	private static final String ARQUIVO_PAGAMENTOS = "pagamentos.txt";
	private List<Pagamento> pagamentos;
	private PersistenciaUtil persistenciaUtil;
	
	public PagamentoService() {
		this.persistenciaUtil = new PersistenciaUtil();
		this.pagamentos = new ArrayList<>();
		carregarPagamentos();
	}
	
	public void CadastrarPagamento(Pagamento p) {
		p.setId("PAG-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
		pagamentos.add(p);
		persistenciaUtil.salvarObjeto(p, ARQUIVO_PAGAMENTOS);
	}
	
	public void carregarPagamentos() {
		
		List<String> linhas = persistenciaUtil.lerArquivo(ARQUIVO_PAGAMENTOS);
		
		for(String linha: linhas) {
			String partes[] = linha.split(";");
			
			if(partes.length > 0) {
				if(partes[1].equalsIgnoreCase("p")) {
					PagamentoPix p = new PagamentoPix(partes[2]);
					p.setId(partes[0]);
					p.setCodigoCopiaCola(partes[3]);
					pagamentos.add(p);
				} 
				
				if(partes[1].equalsIgnoreCase("cc")) {
					PagamentoCartaoCredito cc = new PagamentoCartaoCredito(partes[2], partes[3], Integer.parseInt(partes[6]));
					cc.setId(partes[0]);
					cc.setCv(partes[4]);
					cc.setVencimento(LocalDate.parse(partes[5]));
					pagamentos.add(cc);
				} 
				
				if(partes[1].equalsIgnoreCase("b")) {
					PagamentoBoleto b = new PagamentoBoleto(LocalDate.parse(partes[3]));
					b.setId(partes[0]);
					b.setLinhaDigitavel(partes[2]);
					pagamentos.add(b);
				}
			}
			
		}
	}
	
	public Pagamento buscarPagamentoPeloId(String idPagamento) {
		
		for(Pagamento p: pagamentos) {
			
			String[] partes = p.formatarLinhaArquivo().split(";");
			
			if(partes[0].equals(idPagamento)){
				return p;
			}
			
		}
		
		return null;
		
	}

	public List<Pagamento> getPagamentos() {
		return pagamentos;
	}

	public void setPagamentos(List<Pagamento> pagamentos) {
		this.pagamentos = pagamentos;
	}
	
	
}
