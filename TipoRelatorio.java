package controller;
public enum TipoRelatorio {
    COMPLETO("Relatório Completo"),
    MAIS_VENDIDOS("Apenas Mais Vendidos"),
    EM_FALTA("Apenas Em Falta"),
    EM_EXCESSO("Apenas Em Excesso"),
    EM_PROMOCAO("Apenas Em Promoção");

    private final String titulo;

    TipoRelatorio(String titulo) {
        this.titulo = titulo;
    }

    public String getTitulo() {
        return titulo;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
