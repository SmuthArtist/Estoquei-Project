package model;

public class PrecoInvalidoException extends RuntimeException {

    public PrecoInvalidoException(String mensagem) {
        super(mensagem);
    }

    public PrecoInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}