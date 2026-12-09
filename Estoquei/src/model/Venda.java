package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Venda implements Serializable {
    private String id;
    private LocalDateTime data;
    private List<ItemVenda> itens;
    private String cliente = "";

    public Venda(String id) {
        this(id, LocalDateTime.now());
    }

    public Venda(String id, LocalDateTime data) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O identificador da venda não pode ser vazio.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data da venda não pode ser nula.");
        }
        this.id = id;
        this.data = data;
        this.itens = new ArrayList<>();
    }

    public Venda(String id, LocalDateTime data, String cliente) {
        this(id, data);
        this.cliente = (cliente == null) ? "" : cliente.trim();
    }

    public String getCliente() {
        return cliente;
    }

    
    public void adicionarItem(ItemVenda item) {
        if (item == null) {
            throw new IllegalArgumentException("O item de venda não pode ser nulo.");
        }
        this.itens.add(item);
    }


    public void adicionarProduto(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        PoliticaDePreco politica = produto.getPoliticaDePreco();
        double precoAplicado = (politica != null)
        ? politica.calcularPreco(produto, quantidade)
        : produto.getPrecoUnitario();
        ItemVenda item = new ItemVenda(produto, quantidade, precoAplicado);
        this.itens.add(item);
    }

    public void adicionarProduto(Produto produto, int quantidade, PoliticaDePreco politica) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        double precoAplicado = (politica != null)
        ? politica.calcularPreco(produto, quantidade)
        : produto.getPrecoUnitario();
        ItemVenda item = new ItemVenda(produto, quantidade, precoAplicado);
        this.itens.add(item);
    }

    public boolean removerItem(ItemVenda item) {
        return this.itens.remove(item);
    }


    public double getTotal() {
        double total = 0.0;
        for (ItemVenda item : itens) {
            total += item.getSubtotal();
        }
        return total;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        if (data == null) {
            throw new IllegalArgumentException("A data da venda não pode ser nula.");
        }
        this.data = data;
    }

    public List<ItemVenda> getItens() {
        return Collections.unmodifiableList(itens);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Venda venda)) return false;
        return Objects.equals(id, venda.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("=== Venda #%s | %s | Total: R$ %.2f ===",
        id, data.format(fmt), getTotal()));
        if (itens.isEmpty()) {
            sb.append("\n (nenhum item)");
        } else {
            for (ItemVenda item : itens) {
                sb.append("\n • ").append(item);
            }
        }
        return sb.toString();
    }

}
