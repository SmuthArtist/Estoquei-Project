package model;

public class NaoPerecivel extends Produto {

    private int garantiaMeses; // Opcional (0 se não possuir garantia)

    public NaoPerecivel(String codigo,
                        String nome,
                        double precoUnitario,
                        double custo,
                        int quantidade,
                        int estoqueMinimo,
                        Fornecedor fornecedor,
                        Categoria categoria) {
        this(codigo, nome, precoUnitario, custo, quantidade, estoqueMinimo, fornecedor, categoria, 0);
    }

    public NaoPerecivel(String codigo,
                        String nome,
                        double precoUnitario,
                        double custo,
                        int quantidade,
                        int estoqueMinimo,
                        Fornecedor fornecedor,
                        Categoria categoria,
                        int garantiaMeses) {
        super(codigo, nome, precoUnitario, custo, quantidade, estoqueMinimo, fornecedor, categoria);
        setGarantiaMeses(garantiaMeses);
    }

    @Override
    public String getTipoProduto() {
        return "Não Perecível";
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public void setGarantiaMeses(int garantiaMeses) {
        if (garantiaMeses < 0) {
            throw new IllegalArgumentException("A garantia em meses não pode ser negativa.");
        }
        this.garantiaMeses = garantiaMeses;
    }

   // Em NaoPerecivel.java
@Override
public String toString() {
    String infoGarantia = garantiaMeses > 0
            ? " | Garantia: " + garantiaMeses + (garantiaMeses == 1 ? " mês" : " meses")
            : " | Sem garantia";
    return super.toString() + infoGarantia;
}
}