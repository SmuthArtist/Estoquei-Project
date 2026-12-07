package controller;

import exception.EstoqueInsuficienteException;
import model.ItemVenda;
import model.Produto;
import model.Venda;
import model.preco.PoliticaDePreco;
import repository.Repositorio;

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

    public void adicionarItem(int codigoProduto, int quantidade) throws EstoqueInsuficienteException {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        Produto produto = estoqueController.buscarProdutoPorCodigo(codigoProduto);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado para o código: " + codigoProduto);
        }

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

    public void adicionarItem(String codigoProduto, int quantidade) throws EstoqueInsuficienteException {
        if (codigoProduto == null || codigoProduto.isBlank()) {
            throw new IllegalArgumentException("O código do produto não pode ser vazio.");
        }
        try {
            adicionarItem(Integer.parseInt(codigoProduto.trim()), quantidade);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Código de produto inválido: " + codigoProduto, e);
        }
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
            Produto produto = buscarProdutoAtual(item.getCodigo());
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
            Produto produto = buscarProdutoAtual(item.getCodigo());
            double precoAplicado = item.getPrecoUnitarioAplicado();
            String obsItem = prefixoObs + " | Preço unitário aplicado: " + precoAplicado;
            estoqueController.registrarSaida(produto, item.getQuantidade(), obsItem);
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

    private Produto buscarProdutoAtual(int codigoProduto) {
        Produto produto = estoqueController.buscarProdutoPorCodigo(codigoProduto);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado no estoque para o código: " + codigoProduto);
        }
        return produto;
    }

    public List<ItemVenda> listarItensVendaAtual() {
        return Collections.unmodifiableList(new ArrayList<>(itensPorProduto.values()));
    }

    public List<Venda> listarVendasRegistradas() {
        return Collections.unmodifiableList(vendasRegistradas);
    }

    public List<ItemVenda> listarItensVendidosEntre(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("As datas de início e fim não podem ser nulas.");
        }
        if (fim.isBefore(inicio)) {
            throw new IllegalArgumentException("A data final não pode ser anterior à data inicial.");
        }

        List<ItemVenda> resultado = new ArrayList<>();
        for (Venda venda : vendasRegistradas) {
            if (venda == null || venda.getData() == null) {
                continue;
            }
            LocalDateTime dataVenda = venda.getData();
            boolean dentroDoPeriodo = !dataVenda.isBefore(inicio) && !dataVenda.isAfter(fim);
            if (dentroDoPeriodo && venda.getItens() != null) {
                resultado.addAll(venda.getItens());
            }
        }
        return resultado;
    }
}
