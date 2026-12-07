package model;


import java.io.Serializable;
import java.util.Objects;

public abstract class Produto implements Alertavel, Serializable {

    private String codigo;
    private String nome;
    private double precoUnitario;
    private double custo;
    private int quantidade;
    private int estoqueMinimo;
    private Fornecedor fornecedor;
    private Categoria categoria;
    private PoliticaDePreco politicaDePreco;

    public Produto(String codigo,
                   String nome,
                   double precoUnitario,
                   double custo,
                   int quantidade,
                   int estoqueMinimo,
                   Fornecedor fornecedor,
                   Categoria categoria) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código do produto não pode ser vazio.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do produto não pode ser vazio.");
        }
        if (estoqueMinimo < 0) {
            throw new IllegalArgumentException("O estoque mínimo não pode ser negativo.");
        }

        this.codigo = codigo;
        this.nome = nome;
        this.estoqueMinimo = estoqueMinimo;
        this.fornecedor = fornecedor;
        this.categoria = categoria;
        this.politicaDePreco = new PrecoNormal();

        // Inicializa custo e preço respeitando a ordem e as regras dos setters:
        // primeiro define o custo (>= 0), depois valida o preço (> 0 e >= custo).
        setCusto(custo);
        setPrecoUnitario(precoUnitario);
        setQuantidade(quantidade);
    }

    // --- Implementação de Alertavel ---

    @Override
    public boolean precisaDeAlerta() {
        return estaAbaixoDoEstoqueMinimo();
    }

    @Override
    public String getMensagemAlerta() {
        if (estaAbaixoDoEstoqueMinimo()) {
            return String.format("Estoque baixo para [%s] %s: atual %d, mínimo %d.",
                    codigo, nome, quantidade, estoqueMinimo);
        }
        return "";
    }

    // --- Métodos de Domínio ---

    public abstract String getTipoProduto();

    public double calcularPrecoVenda(int qtdSolicitada) {
        if (politicaDePreco == null) {
            return precoUnitario;
        }
        return politicaDePreco.calcularPreco(this, qtdSolicitada);
    }

    public void adicionarEstoque(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException("A quantidade a adicionar deve ser maior que zero.");
        }
        setQuantidade(this.quantidade + qtd);
    }

    public void removerEstoque(int qtd) throws EstoqueInsuficienteException {
        if (qtd <= 0) {
            throw new IllegalArgumentException("A quantidade a remover deve ser maior que zero.");
        }
        if (qtd > this.quantidade) {
            throw new EstoqueInsuficienteException(
                    "Estoque insuficiente para '" + this.nome +
                    "'. Disponível: " + this.quantidade + ", Solicitado: " + qtd
            );
        }
        setQuantidade(this.quantidade - qtd);
    }

    public boolean estaAbaixoDoEstoqueMinimo() {
        return this.quantidade < this.estoqueMinimo;
    }

    // --- Getters e Setters com Validação ---

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código do produto não pode ser vazio.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do produto não pode ser vazio.");
        }
        this.nome = nome;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        if (precoUnitario <= 0) {
            throw new PrecoInvalidoException(
                    String.format("O preço unitário de '%s' deve ser maior que zero (informado: R$ %.2f).",
                            nome != null ? nome : codigo, precoUnitario)
            );
        }
        if (precoUnitario < this.custo) {
            throw new PrecoInvalidoException(
                    String.format("O preço unitário (R$ %.2f) não pode ser menor que o custo (R$ %.2f) do produto '%s'.",
                            precoUnitario, this.custo, nome != null ? nome : codigo)
            );
        }
        this.precoUnitario = precoUnitario;
    }

    public double getCusto() {
        return custo;
    }

    public void setCusto(double custo) {
        if (custo < 0) {
            throw new PrecoInvalidoException(
                    String.format("O custo do produto '%s' não pode ser negativo (informado: R$ %.2f).",
                            nome != null ? nome : codigo, custo)
            );
        }
        if (this.precoUnitario > 0 && this.precoUnitario < custo) {
            throw new PrecoInvalidoException(
                    String.format("O custo (R$ %.2f) não pode ser maior que o preço unitário atual (R$ %.2f) do produto '%s'.",
                            custo, this.precoUnitario, nome != null ? nome : codigo)
            );
        }
        this.custo = custo;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException(
                    String.format("A quantidade em estoque de '%s' não pode ser negativa (informada: %d).",
                            nome != null ? nome : codigo, quantidade)
            );
        }
        this.quantidade = quantidade;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(int estoqueMinimo) {
        if (estoqueMinimo < 0) {
            throw new IllegalArgumentException("O estoque mínimo não pode ser negativo.");
        }
        this.estoqueMinimo = estoqueMinimo;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public PoliticaDePreco getPoliticaDePreco() {
        return politicaDePreco;
    }

    public void setPoliticaDePreco(PoliticaDePreco politicaDePreco) {
        this.politicaDePreco = politicaDePreco;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Produto produto)) return false;
        return Objects.equals(codigo, produto.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Qtd: %d (Mín: %d) | Custo: R$ %.2f | Preço: R$ %.2f",
                codigo, nome, getTipoProduto(), quantidade, estoqueMinimo, custo, precoUnitario);
    }
}