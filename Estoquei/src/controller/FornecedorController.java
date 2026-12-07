package controller;

import model.Fornecedor;
import model.Produto;
import model.Repositorio;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class FornecedorController {

    private final EstoqueController estoqueController;
    private final Map<String, Fornecedor> fornecedoresPorCodigo;
    private final Fornecedor fornecedorSemCadastro;
    private double multiplicadorReposicao;
    private Repositorio<Fornecedor, String> fornecedorRepo;

    public FornecedorController(EstoqueController estoqueController) {
        this(estoqueController, 2.0);
    }

    public FornecedorController(EstoqueController estoqueController, double multiplicadorReposicao) {
        this.estoqueController = Objects.requireNonNull(
                estoqueController, "O EstoqueController não pode ser nulo."
        );
        this.fornecedoresPorCodigo = new LinkedHashMap<>();
        this.fornecedorSemCadastro = new Fornecedor(
                "SEM-FORN", "Fornecedor Não Informado", null, null, null
        );
        setMultiplicadorReposicao(multiplicadorReposicao);
    }

    public void registrarFornecedor(Fornecedor fornecedor) {
        if (fornecedor == null || fornecedor.getCodigo() == null || fornecedor.getCodigo().isBlank()) {
            throw new IllegalArgumentException("O código do fornecedor é obrigatório.");
        }
        fornecedoresPorCodigo.put(fornecedor.getCodigo().trim().toUpperCase(Locale.ROOT), fornecedor);
    }

    /** Liga o arquivo de fornecedores: carrega os já gravados e passa a gravar os novos. */
    public void setRepositorio(Repositorio<Fornecedor, String> repositorio) {
        this.fornecedorRepo = repositorio;
        for (Fornecedor f : repositorio.listarTodos()) {
            registrarFornecedor(f);
        }
    }

    /**
     * Cadastra um fornecedor novo (o código é gerado automaticamente).
     *
     * @throws IllegalArgumentException se o nome estiver vazio ou já existir fornecedor com o mesmo nome
     */
    public Fornecedor cadastrarFornecedor(String nome, String cnpj, String telefone, String email) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do fornecedor.");
        }
        for (Fornecedor existente : fornecedoresPorCodigo.values()) {
            if (existente.getNome().equalsIgnoreCase(nome.trim())) {
                throw new IllegalArgumentException("Já existe um fornecedor com esse nome.");
            }
        }
        int numero = fornecedoresPorCodigo.size() + 1;
        String codigo = String.format("F%02d", numero);
        while (fornecedoresPorCodigo.containsKey(codigo)) {
            numero++;
            codigo = String.format("F%02d", numero);
        }
        Fornecedor fornecedor = new Fornecedor(codigo, nome.trim(), cnpj.trim(), telefone.trim(), email.trim());
        registrarFornecedor(fornecedor);
        if (fornecedorRepo != null) {
            fornecedorRepo.salvar(fornecedor);
        }
        return fornecedor;
    }

    public List<Fornecedor> listarFornecedores() {
        return new ArrayList<>(fornecedoresPorCodigo.values());
    }

    public double getMultiplicadorReposicao() {
        return multiplicadorReposicao;
    }

    public void setMultiplicadorReposicao(double multiplicadorReposicao) {
        if (multiplicadorReposicao < 1.0) {
            throw new IllegalArgumentException(
                    "O multiplicador de reposição deve ser maior ou igual a 1.0."
            );
        }
        this.multiplicadorReposicao = multiplicadorReposicao;
    }

    public Map<Fornecedor, List<Produto>> gerarListaCompraPorFornecedor() {
        List<Produto> produtos = estoqueController.listarProdutos();
        if (produtos == null || produtos.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Fornecedor, List<Produto>> agrupado = produtos.stream()
                .filter(Objects::nonNull)
                .filter(Produto::estaAbaixoDoEstoqueMinimo)
                .collect(Collectors.groupingBy(
                        this::resolverFornecedor,
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                Collections::unmodifiableList
                        )
                ));

        return Collections.unmodifiableMap(agrupado);
    }

    public int calcularQuantidadeReposicao(Produto produto) {
        Objects.requireNonNull(produto, "O produto não pode ser nulo.");
        int baseMinima = Math.max(produto.getEstoqueMinimo(), 1);
        int metaEstoque = (int) Math.ceil(baseMinima * multiplicadorReposicao);
        return Math.max(metaEstoque - produto.getQuantidade(), 1);
    }

    public double calcularCustoEstimadoProduto(Produto produto) {
        Objects.requireNonNull(produto, "O produto não pode ser nulo.");
        int qtd = calcularQuantidadeReposicao(produto);
        double subtotal = qtd * produto.getCusto();
        return Math.round(subtotal * 100.0) / 100.0;
    }

    public double calcularCustoTotalFornecedor(List<Produto> produtosDoFornecedor) {
        if (produtosDoFornecedor == null || produtosDoFornecedor.isEmpty()) {
            return 0.0;
        }
        double total = produtosDoFornecedor.stream()
                .filter(Objects::nonNull)
                .mapToDouble(this::calcularCustoEstimadoProduto)
                .sum();
        return Math.round(total * 100.0) / 100.0;
    }

    private Fornecedor resolverFornecedor(Produto produto) {
        if (produto == null) {
            return fornecedorSemCadastro;
        }

        Object direto = invocarGetterSeExistir(produto, "getFornecedor");
        if (direto instanceof Fornecedor f) {
            if (f.getCodigo() != null && !f.getCodigo().isBlank()) {
                Fornecedor cadastrado = fornecedoresPorCodigo.get(f.getCodigo().trim().toUpperCase(Locale.ROOT));
                return cadastrado != null ? cadastrado : f;
            }
            return f;
        }

        Object codFornecedor = invocarGetterSeExistir(produto, "getCodigoFornecedor");
        if (codFornecedor == null) {
            codFornecedor = invocarGetterSeExistir(produto, "getFornecedorCodigo");
        }
        if (codFornecedor instanceof String cod && !cod.isBlank()) {
            Fornecedor cadastrado = fornecedoresPorCodigo.get(cod.trim().toUpperCase(Locale.ROOT));
            if (cadastrado != null) {
                return cadastrado;
            }
        }

        return fornecedorSemCadastro;
    }

    private Object invocarGetterSeExistir(Object alvo, String nomeMetodo) {
        try {
            Method metodo = alvo.getClass().getMethod(nomeMetodo);
            return metodo.invoke(alvo);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}