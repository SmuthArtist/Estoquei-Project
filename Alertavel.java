package model;

public interface Alertavel {

    /**
     * Indica se o objeto exige algum alerta no momento.
     */
    boolean precisaDeAlerta();

    /**
     * Retorna a mensagem descritiva do alerta, caso exista.
     */
    String getMensagemAlerta();
}