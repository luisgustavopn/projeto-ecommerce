package br.com.ecommerce.exception;

public class AcessoNegadoException extends Exception {
    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}