package br.com.ecommerce.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PersistenciaUtil {
	
	public void salvarObjeto(ObjetoSerializavel objeto, String nomeArquivo) {
		
		try (BufferedWriter bw = new BufferedWriter(new FileWriter(nomeArquivo, true))){
			bw.write(objeto.formatarLinhaArquivo());
			bw.newLine();
			System.out.println("Arquivo criado e escrito com sucesso!");
		} catch (IOException e) {
			System.err.println("Erro ao escrever no arquivo" + e.getMessage());
		}
		
	}
	
	public List<String> lerArquivo(String nomeArquivo) {
		
		List<String> dados = new ArrayList<String>();
		
		try (BufferedReader br =  new BufferedReader(new FileReader(nomeArquivo))) {
			String linha = "";
			
			while((linha = br.readLine()) != null) {
				dados.add(linha);
			}
			
		} catch (Exception e) {
			System.out.println("Erro: " + e.getMessage());
		}
		
		return dados;
	}

}
