package br.com.ecommerce.model;

import java.time.LocalDate;

import br.com.ecommerce.exception.CupomInvalidoException;
import br.com.ecommerce.util.ObjetoSerializavel;

public class CupomDesconto implements ObjetoSerializavel {

    private String codigo;
    private double percentualDesconto;
    private LocalDate validade;
    private double valorMinimoPedido;
    private int usosRestantes;

    public CupomDesconto(String codigo, double percentual, LocalDate validade, double valorMinimo, int usos) {
        if (codigo == null || codigo.isEmpty()) {
            throw new IllegalArgumentException("O código do cupom não pode ser vazio.");
        }
        if (percentual <= 0 || percentual > 100) {
            throw new IllegalArgumentException("O percentual de desconto deve ser entre 0 e 100.");
        }
        if (validade == null) {
            throw new IllegalArgumentException("A validade do cupom não pode ser nula.");
        }
        if (valorMinimo < 0 || usos < 0) {
            throw new IllegalArgumentException("Valor mínimo e usos não podem ser negativos.");
        }

        this.codigo = codigo.toUpperCase();
        this.percentualDesconto = percentual;
        this.validade = validade;
        this.valorMinimoPedido = valorMinimo;
        this.usosRestantes = usos;
    }

    public boolean isValido(double valorPedido) {
        if (LocalDate.now().isAfter(validade)) {
            return false;
        }
        if (usosRestantes <= 0) {
            return false;
        }
        if (valorPedido < valorMinimoPedido) {
            return false;
        }
        return true;
    }

    public double aplicarDesconto(double valorPedido) {
        if (!isValido(valorPedido)) {
            throw new CupomInvalidoException("Cupom " + codigo + " inválido, expirado ou abaixo do valor mínimo.");
        }
        return valorPedido * (percentualDesconto / 100.0);
    }

    public void registrarUso() {
        if (usosRestantes <= 0) {
            throw new CupomInvalidoException("O cupom " + codigo + " não possui mais usos disponíveis.");
        }
        usosRestantes--;
    }

    public String getCodigo() {
        return codigo;
    }

    public double getPercentualDesconto() {
        return percentualDesconto;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public double getValorMinimoPedido() {
        return valorMinimoPedido;
    }

    public int getUsosRestantes() {
        return usosRestantes;
    }

    @Override
    public String formatarLinhaArquivo() {
        return codigo + ";" + percentualDesconto + ";" + validade + ";" + valorMinimoPedido + ";" + usosRestantes;
    }
}
