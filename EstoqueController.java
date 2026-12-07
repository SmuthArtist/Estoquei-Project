package controller;

import exception.EstoqueInsuficienteException;
import model.Alertavel;
import model.MovimentoEstoque;
import model.Produto;
import repository.Repositorio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class EstoqueController {

    private final List<Produto> produtos;
    private final List<MovimentoEstoque> movimentos;
    private final Map<String, Produto> produtosPorCodigo;
    private final Repositorio<Produto, String> produtoRepo;

    public EstoqueController() {
        this(new ArrayList<>(), new ArrayList<>(), null);
    }

    public EstoqueController(List<Produto> produtos, List<MovimentoEstoque> movimentos) {
        this(produtos, movimentos, null);
    }

    public EstoqueController(List<Produto> produtos,
                             List<MovimentoEstoque> movimentos,
                             Repositorio<Produto, String> produtoRepo) {
        this.produtoRepo = produtoRepo;
        this.produtos = new ArrayList<>();
        this.movimentos = (movimentos != null) ? new ArrayList<>(movimentos) : new ArrayList<>();
        this.produtosPorCodigo = new HashMap<>();

        List<Produto> fonte = (produtos != null && !produtos.isEmpty())
                ? produtos
                : (produtoRepo != null && produtoRepo.listarTodos() != null ? produtoRepo.listarTodos() : List.of());

        for (Produto p : fonte) {
            if (p != null && p.getCodigo() != null && !p.getCodigo().isBlank()) {
                String chave = normalizarCodigo(p.getCodigo());
                if (!this.produtosPorCodigo.containsKey(chave)) {
                    this.produtos.add(p);
                    this.produtosPorCodigo.put(chave, p);
                }
            }
        }
    }

    public Produto buscarProdutoPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código do produto não pode ser vazio.");
        }

        String chave = normalizarCodigo(codigo);
        Produto encontrado = produtosPorCodigo.get(chave);

        if (encontrado == null) {
            throw new IllegalArgumentException(
                    "Produto com código '" + codigo.trim() + "' não encontrado."
            );
        }

        return encontrado;
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase(Locale.ROOT);
    }

    public void cadastrarProduto(Produto produto) {
        if (produto == null || produto.getCodigo() == null || produto.getCodigo().isBlank()) {
            throw new IllegalArgumentException("O código do produto é obrigatório.");
        }

        String chave = normalizarCodigo(produto.getCodigo());
        if (produtosPorCodigo.containsKey(chave)) {
            throw new IllegalArgumentException(
                    "Já existe um produto cadastrado com o código '" + produto.getCodigo() + "'."
            );
        }

        produtos.add(produto);
        produtosPorCodigo.put(chave, produto);
        sincronizarProduto(produto);
    }

    public void registrarEntrada(String codigoProduto, int quantidade, String observacao) {
        Produto produto = buscarProdutoPorCodigo(codigoProduto);
        registrarEntrada(produto, quantidade, observacao);
    }

    public void registrarEntrada(Produto produto, int quantidade, String observacao) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade de entrada deve ser maior que zero.");
        }

        produto.adicionarEstoque(quantidade);
        sincronizarProduto(produto);

        MovimentoEstoque movimento = new MovimentoEstoque(
                produto,
                "ENTRADA",
                quantidade,
                LocalDateTime.now(),
                observacao
        );
        movimentos.add(movimento);
    }

    public void registrarSaida(String codigoProduto, int quantidade, String observacao)
            throws EstoqueInsuficienteException {
        Produto produto = buscarProdutoPorCodigo(codigoProduto);
        registrarSaida(produto, quantidade, observacao);
    }

    public void registrarSaida(Produto produto, int quantidade, String observacao)
            throws EstoqueInsuficienteException {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade de saída deve ser maior que zero.");
        }

        produto.removerEstoque(quantidade);
        sincronizarProduto(produto);

        MovimentoEstoque movimento = new MovimentoEstoque(
                produto,
                "SAIDA",
                quantidade,
                LocalDateTime.now(),
                observacao
        );
        movimentos.add(movimento);
    }

    public void sincronizarProduto(Produto produto) {
        if (produto == null) {
            return;
        }
        if (produto.getCodigo() != null && !produto.getCodigo().isBlank()) {
            produtosPorCodigo.put(normalizarCodigo(produto.getCodigo()), produto);
            if (!produtos.contains(produto)) {
                produtos.add(produto);
            }
        }
        if (produtoRepo != null) {
            produtoRepo.salvar(produto);
        }
    }

    public List<Produto> listarProdutosAbaixoEstoqueMinimo() {
        return produtos.stream()
                .filter(p -> p != null && p.estaAbaixoDoEstoqueMinimo())
                .collect(Collectors.toList());
    }

    public List<Alertavel> listarAlertasAtivos() {
        return produtos.stream()
                .filter(p -> p != null && p.precisaDeAlerta())
                .collect(Collectors.toList());
    }

    public List<Produto> listarProdutos() {
        return produtos;
    }

    public List<MovimentoEstoque> listarMovimentos() {
        return movimentos;
    }

    public List<Produto> buscarProdutosPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O termo de busca por nome não pode ser vazio.");
        }

        String termo = nome.trim().toLowerCase(Locale.ROOT);

        return produtos.stream()
                .filter(p -> p != null
                        && p.getNome() != null
                        && p.getNome().toLowerCase(Locale.ROOT).contains(termo))
                .collect(Collectors.toList());
    }
}