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

	public void editarObjeto(ObjetoSerializavel objetoAntigo, ObjetoSerializavel objetoEditado, String nomeArquivo) {
	    List<String> dados = lerArquivo(nomeArquivo);
	    String novaLinha = objetoEditado.formatarLinhaArquivo();
	    String id = novaLinha.split(";")[0];

	    int indice = -1;
	    for (int i = 0; i < dados.size(); i++) {
	        if (dados.get(i).startsWith(id + ";")) {
	            indice = i;
	            break;
	        }
	    }

	    if (indice == -1) {
	        System.out.println("Objeto não encontrado!");
	        return;
	    }

	    dados.set(indice, novaLinha);
	    reescrever(dados, nomeArquivo);
	    System.out.println("Objeto editado com sucesso!");
	}

	public void removerObjeto(ObjetoSerializavel objeto, String nomeArquivo) {
	    List<String> dados = lerArquivo(nomeArquivo);
	    String id = objeto.formatarLinhaArquivo().split(";")[0];

	    boolean removido = dados.removeIf(l -> l.startsWith(id + ";"));
	    reescrever(dados, nomeArquivo);
	    System.out.println(removido ? "Objeto removido com sucesso!" : "Objeto não encontrado!");
	}

	private void reescrever(List<String> dados, String nomeArquivo) {
	    try (BufferedWriter bw = new BufferedWriter(new FileWriter(nomeArquivo))) {
	        for (String linha : dados) {
	            bw.write(linha);
	            bw.newLine();
	        }
	    } catch (IOException e) {
	        System.err.println("Erro ao reescrever o arquivo: " + e.getMessage());
	    }
	}

	public List<String> lerArquivo(String nomeArquivo) {

		List<String> dados = new ArrayList<String>();

		try (BufferedReader br =  new BufferedReader(new FileReader(nomeArquivo))) {
			String linha = "";

			while((linha = br.readLine()) != null) {
				if (!linha.trim().isEmpty()) {
					dados.add(linha);
				}
			}

		} catch (Exception e) {
			try (BufferedWriter bw = new BufferedWriter(new FileWriter(nomeArquivo))){
				bw.write("");
				System.out.println("Arquivo "+ nomeArquivo  +" criado com sucesso!");
			} catch (IOException e2) {
				System.err.println("Erro ao escrever no arquivo" + e.getMessage());
			}
		}

		return dados;
	}

}