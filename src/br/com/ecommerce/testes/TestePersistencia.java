package br.com.ecommerce.testes;

import java.util.List;
import java.util.Scanner;
import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.util.PersistenciaUtil;

public class TestePersistencia {
	public static void main(String[] args) {
		
		Scanner in = new Scanner(System.in);
		
		System.out.println("======= CADASTRO DE ENDEREÇO ======\n");
		
		System.out.println("Digite o cep: ");
		String cep = in.nextLine();
		
		System.out.println("Digite o logradouro: ");
		String logradouro = in.nextLine();
		
		System.out.println("Digite o número: ");
		String numero = in.nextLine();
		
		System.out.println("Digite a cidade: ");
		String cidade = in.nextLine();
		
		System.out.println("Digite a sigla da UF: ");
		String uf = in.nextLine();
		
		Endereco e = new Endereco(cep, logradouro, numero, cidade, uf);
		
		PersistenciaUtil dao = new PersistenciaUtil();
		dao.salvarObjeto(e, "enderecos.txt");
		
		
		System.out.println("\n========= ENDEREÇOS CADASTRADOS ========\n");
		
		List<String> enderecos = dao.lerArquivo("enderecos.txt");
		
		for(String endereco: enderecos) {
			
			String dados[] = endereco.split(";");
			
			Endereco item = new Endereco(dados[0], dados[1], dados[2], dados[3], dados[4]);
			
			System.out.println(item.toString());
			
		}
		
	}

}
