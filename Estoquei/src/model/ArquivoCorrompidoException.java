package model;

public class ArquivoCorrompidoException extends Exception {

    public ArquivoCorrompidoException(String mensagem) {
        super(mensagem);
    }

    public ArquivoCorrompidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}