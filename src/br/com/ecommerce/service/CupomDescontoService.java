package br.com.ecommerce.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.ecommerce.model.CupomDesconto;
import br.com.ecommerce.util.ObjetoSerializavel;
import br.com.ecommerce.util.PersistenciaUtil;

public class CupomDescontoService {

    private static final String ARQUIVO_CUPONS = "cupons.txt";
    private List<CupomDesconto> cupons;
    private PersistenciaUtil persistencia;

    public CupomDescontoService() {
        this.persistencia = new PersistenciaUtil();
        this.cupons = new ArrayList<>();
        carregarCupons();
    }

    private void carregarCupons() {
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_CUPONS);
        for (String linha : linhas) {
            String[] partes = linha.split(";");
            if (partes.length >= 5) {
                CupomDesconto cupom = new CupomDesconto(
                        partes[0],
                        Double.parseDouble(partes[1]),
                        LocalDate.parse(partes[2]),
                        Double.parseDouble(partes[3]),
                        Integer.parseInt(partes[4])
                );
                cupons.add(cupom);
            }
        }
    }

    public CupomDesconto cadastrarCupom(String codigo, double percentual, LocalDate validade, double valorMinimo, int usos) {
        if (buscarPorCodigo(codigo) != null) {
            throw new IllegalArgumentException("Já existe um cupom cadastrado com o código " + codigo);
        }

        CupomDesconto cupom = new CupomDesconto(codigo, percentual, validade, valorMinimo, usos);
        cupons.add(cupom);
        persistencia.salvarObjeto(cupom, ARQUIVO_CUPONS);
        return cupom;
    }

    public CupomDesconto buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (CupomDesconto c : cupons) {
            if (c.getCodigo().equalsIgnoreCase(codigo)) {
                return c;
            }
        }
        return null;
    }

    public boolean removerCupom(String codigo) {
        CupomDesconto cupom = buscarPorCodigo(codigo);
        if (cupom != null) {
            cupons.remove(cupom);
            return true;
        }
        return false;
    }

    public void atualizarCupomNoArquivo(CupomDesconto cupom) {
        List<String> linhas = persistencia.lerArquivo(ARQUIVO_CUPONS);
        for (String linha : linhas) {
            if (linha.startsWith(cupom.getCodigo() + ";")) {
                ObjetoSerializavel antigo = () -> linha;
                persistencia.editarObjeto(antigo, cupom, ARQUIVO_CUPONS);
                return;
            }
        }
    }

    public List<CupomDesconto> getCupons() {
        return cupons;
    }
}
