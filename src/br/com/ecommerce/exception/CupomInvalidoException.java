package br.com.ecommerce.exception;

public class CupomInvalidoException extends RuntimeException {

    public CupomInvalidoException(String mensagem) {
        super(mensagem);
    }
}
