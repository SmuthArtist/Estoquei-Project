package controller;

import exception.EstoqueInsuficienteException;
import model.ItemVenda;
import model.Produto;
import model.Venda;
import model.preco.PoliticaDePreco;
import src.repository.Repositorio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class VendaController {

    private final EstoqueController estoqueController;
    private final Repositorio<Venda, String> vendaRepo;
    private PoliticaDePreco politicaDePreco;
    private final Map<Produto, ItemVenda> itensPorProduto;
    private final List<Venda> vendasRegistradas;

    public VendaController(EstoqueController estoqueController, PoliticaDePreco politicaDePreco) {
        this(estoqueController, politicaDePreco, null);
    }

    public VendaController(EstoqueController estoqueController,
                           PoliticaDePreco politicaDePreco,
                           Repositorio<Venda, String> vendaRepo) {
        this.estoqueController = Objects.requireNonNull(
                estoqueController, "O Estoque não pode ser nulo."
        );
        this.politicaDePreco = politicaDePreco;
        this.vendaRepo = vendaRepo;
        this.itensPorProduto = new LinkedHashMap<>();
        this.vendasRegistradas = new ArrayList<>();
    }

    public void setPoliticaDePreco(PoliticaDePreco politicaDePreco) {
        this.politicaDePreco = politicaDePreco;
    }

    public PoliticaDePreco getPoliticaDePreco() {
        return this.politicaDePreco;
    }

    public void iniciarVenda() {
        itensPorProduto.clear();
    }

    @Deprecated
    public void IniciarVenda() {
        iniciarVenda();
    }

    public void adicionarItem(String codigoProduto, int quantidade) throws EstoqueInsuficienteException {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        Produto produto = estoqueController.buscarProdutoPorCodigo(codigoProduto);

        if (produto.getQuantidade() < quantidade) {
            throw new EstoqueInsuficienteException(
                    "Estoque insuficiente para '" + produto.getNome()
                            + "'. Disponível: " + produto.getQuantidade()
                            + ", solicitado: " + quantidade
            );
        }

        ItemVenda itemExistente = itensPorProduto.get(produto);

        if (itemExistente != null) {
            int novaQuantidade = itemExistente.getQuantidade() + quantidade;
            if (produto.getQuantidade() < novaQuantidade) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente para somar ao item '" + produto.getNome()
                                + "'. Disponível: " + produto.getQuantidade()
                );
            }
            double novoPrecoUnitario = calcularPrecoUnitario(produto, novaQuantidade);
            itemExistente.setQuantidade(novaQuantidade);
            itemExistente.setPrecoUnitarioAplicado(novoPrecoUnitario);
            return;
        }

        double precoAplicado = calcularPrecoUnitario(produto, quantidade);
        itensPorProduto.put(produto, new ItemVenda(produto, quantidade, precoAplicado));
    }

    private double calcularPrecoUnitario(Produto produto, int quantidade) {
        if (politicaDePreco != null) {
            return politicaDePreco.calcularPreco(produto, quantidade);
        }
        return produto.calcularPrecoVenda(quantidade);
    }

    public double calcularTotalVenda() {
        return itensPorProduto.values().stream()
                .mapToDouble(ItemVenda::getSubtotal)
                .sum();
    }

    public double concluirVenda(String observacao) throws EstoqueInsuficienteException {
        if (itensPorProduto.isEmpty()) {
            throw new IllegalStateException("Não é possível concluir uma venda sem itens.");
        }

        for (ItemVenda item : itensPorProduto.values()) {
            Produto produto = item.getProduto();
            if (produto.getQuantidade() < item.getQuantidade()) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente para concluir item '" + produto.getNome()
                                + "'. Disponível: " + produto.getQuantidade()
                                + ", necessário: " + item.getQuantidade()
                );
            }
        }

        List<ItemVenda> itensSnapshot = new ArrayList<>(itensPorProduto.values());

        String prefixoObs = (observacao != null && !observacao.isBlank())
                ? observacao.trim()
                : "Venda";

        for (ItemVenda item : itensSnapshot) {
            String obsItem = prefixoObs + " | Preço unitário aplicado: " + item.getPrecoUnitarioAplicado();
            estoqueController.registrarSaida(item.getProduto(), item.getQuantidade(), obsItem);
        }

        Venda venda = new Venda(
                "VND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT),
                LocalDateTime.now()
        );
        for (ItemVenda item : itensSnapshot) {
            venda.adicionarItem(item);
        }

        double totalVenda = venda.getTotal();
        vendasRegistradas.add(venda);
        if (vendaRepo != null) {
            vendaRepo.salvar(venda);
        }

        itensPorProduto.clear();
        return totalVenda;
    }

    public List<ItemVenda> listarItensVendaAtual() {
        return Collections.unmodifiableList(new ArrayList<>(itensPorProduto.values()));
    }

    public List<Venda> listarVendasRegistradas() {
        return Collections.unmodifiableList(vendasRegistradas);
    }
}