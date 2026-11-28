package br.com.ecommerce.exception;

public class AutenticacaoInvalidaException extends Exception {
    public AutenticacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}