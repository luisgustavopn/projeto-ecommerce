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
		int indice = dados.indexOf(objetoAntigo.formatarLinhaArquivo());

		if (indice != -1) {

			dados.set(indice, objetoEditado.formatarLinhaArquivo());

			try (BufferedWriter bw = new BufferedWriter(new FileWriter(nomeArquivo))) {

				bw.write(String.join(System.lineSeparator(), dados));
				bw.newLine();

				System.out.println("Objeto editado com sucesso!");

			} catch (IOException e) {
				System.err.println("Erro ao sobrescrever o arquivo: " + e.getMessage());
			}

		} else {
			System.out.println("Objeto não encontrado!");
		}
	}

	public void removerObjeto(ObjetoSerializavel objeto, String nomeArquivo) {
		List<String> dados = lerArquivo(nomeArquivo);
		dados.remove(objeto.formatarLinhaArquivo());

		try (BufferedWriter bw = new BufferedWriter(new FileWriter(nomeArquivo))) {

			if (!dados.isEmpty()) {
				bw.write(String.join(System.lineSeparator(), dados));
				bw.newLine();
			}

			System.out.println("Objeto removido com sucesso!");

		} catch (IOException e) {
			System.err.println("Erro ao remover o objeto no arquivo: " + e.getMessage());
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
			System.out.println("Erro: " + e.getMessage());
		}

		return dados;
	}

}