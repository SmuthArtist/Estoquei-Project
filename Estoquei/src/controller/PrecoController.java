package controller;

import model.PrecoInvalidoException;
import model.HistoricoPreco;
import model.ItemVenda;
import model.Perecivel;
import model.PrecoPromocional;
import model.Produto;
import model.SugestaoPreco;
import model.Venda;
import model.PoliticaDePreco;
import model.PrecoNormal;
import model.PrecoPorQuantidade;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class PrecoController {

    private static final int LIMIAR_VOLUME_ATACADO = 6;
    private static final int DIAS_ALERTA_VALIDADE = 7;        // perecível vence em até 7 dias
    private static final double DESCONTO_VALIDADE = 0.20;     // desconto sugerido para perecível perto de vencer

    private final EstoqueController estoqueController;
    private VendaController vendaController;
    private boolean podeAlterarPrecos = true;
    private final Map<String, SugestaoPreco> sugestoesPorId;
    private final List<HistoricoPreco> historicoPrecos;

    private PoliticaDePreco politicaPadrao;
    private int contadorSugestoes;

    private double fatorAltaDemanda;
    private double percentualAumento;
    private double fatorBaixaDemanda;
    private double percentualReducao;

    public PrecoController(EstoqueController estoqueController) {
        this(estoqueController, new PrecoNormal());
    }

    public PrecoController(EstoqueController estoqueController, PoliticaDePreco politicaPadrao) {
        this.estoqueController = Objects.requireNonNull(
                estoqueController, "O EstoqueController não pode ser nulo."
        );
        this.politicaPadrao = Objects.requireNonNull(
                politicaPadrao, "A política de preço padrão não pode ser nula."
        );
        this.sugestoesPorId = new LinkedHashMap<>();
        this.historicoPrecos = new ArrayList<>();
        this.contadorSugestoes = 0;

        this.fatorAltaDemanda = 1.5;
        this.percentualAumento = 0.10;
        this.fatorBaixaDemanda = 0.25;
        this.percentualReducao = 0.10;
    }

    public PoliticaDePreco getPoliticaPadrao() {
        return politicaPadrao;
    }

    public void setPoliticaPadrao(PoliticaDePreco politicaPadrao) {
        this.politicaPadrao = Objects.requireNonNull(
                politicaPadrao, "A política de preço não pode ser nula."
        );
    }

    public void configurarParametros(double fatorAltaDemanda,
                                     double percentualAumento,
                                     double fatorBaixaDemanda,
                                     double percentualReducao) {
        if (fatorAltaDemanda <= 0.0 || fatorBaixaDemanda < 0.0) {
            throw new IllegalArgumentException(
                    "Fatores inválidos: fatorAltaDemanda deve ser maior que 0 e fatorBaixaDemanda maior ou igual a 0."
            );
        }
        validarPercentual(percentualAumento, "percentual de aumento");
        validarPercentual(percentualReducao, "percentual de redução");

        this.fatorAltaDemanda = fatorAltaDemanda;
        this.percentualAumento = percentualAumento;
        this.fatorBaixaDemanda = fatorBaixaDemanda;
        this.percentualReducao = percentualReducao;
    }

    public double simularPrecoComPolitica(Produto produto, int quantidade, PoliticaDePreco politica) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        PoliticaDePreco politicaAtiva = (politica != null) ? politica : this.politicaPadrao;
        return arredondarMoeda(politicaAtiva.calcularPreco(produto, quantidade));
    }

    public Map<String, Integer> consolidarVendasPorProduto(List<ItemVenda> itensVendidos) {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        if (itensVendidos == null || itensVendidos.isEmpty()) {
            return mapa;
        }

        for (ItemVenda item : itensVendidos) {
            if (item == null || item.getProduto() == null || item.getProduto().getCodigo() == null) {
                continue;
            }
            String codigo = item.getProduto().getCodigo().trim().toUpperCase(Locale.ROOT);
            if (!codigo.isEmpty()) {
                mapa.merge(codigo, item.getQuantidade(), Integer::sum);
            }
        }
        return mapa;
    }

    public List<SugestaoPreco> gerarSugestoesPorItensVendidos(int diasAnalisados,
                                                               List<ItemVenda> itensVendidos) {
        return gerarSugestoesOfertaDemanda(diasAnalisados, consolidarVendasPorProduto(itensVendidos));
    }

    public List<SugestaoPreco> gerarSugestoesOfertaDemanda(int diasAnalisados,
                                                          Map<String, Integer> vendasPorCodigo) {
        if (diasAnalisados <= 0) {
            throw new IllegalArgumentException("O período em dias deve ser maior que zero.");
        }

        Map<String, Integer> vendasSeguras = (vendasPorCodigo != null)
                ? vendasPorCodigo
                : Collections.emptyMap();

        List<Produto> produtos = estoqueController.listarProdutos();
        List<SugestaoPreco> novasSugestoes = new ArrayList<>();

        for (Produto produto : produtos) {
            if (produto == null || produto.getCodigo() == null || produto.getCodigo().isBlank()) {
                continue;
            }

            // Produto em promoção tem o preço reduzido de propósito: não recebe sugestão.
            if (produto.getPoliticaDePreco() instanceof PrecoPromocional) {
                continue;
            }

            String codigoNormalizado = produto.getCodigo().trim().toUpperCase(Locale.ROOT);
            int vendidas = vendasSeguras.getOrDefault(codigoNormalizado, 0);
            int estoque = produto.getQuantidade();
            double precoAtual = produto.getPrecoUnitario();

            double precoSugerido = calcularPrecoSugerido(produto, estoque, vendidas);
            if (precoSugerido <= 0.0) {
                continue;
            }

            precoSugerido = arredondarMoeda(precoSugerido);
            if (precoSugerido < produto.getCusto() || Math.abs(precoSugerido - precoAtual) < 0.01) {
                continue;
            }

            boolean ehAumento = precoSugerido > precoAtual;
            String motivo = montarMotivo(produto, estoque, vendidas, diasAnalisados, ehAumento);

            String id = "SUG-" + (++contadorSugestoes);
            SugestaoPreco sugestao = new SugestaoPreco(
                    id, produto, precoAtual, precoSugerido, estoque, vendidas, motivo
            );
            sugestoesPorId.put(id, sugestao);
            novasSugestoes.add(sugestao);
        }

        return novasSugestoes;
    }

    /** Só o gerente pode alterar preços e aprovar/rejeitar sugestões. */
    public void setPodeAlterarPrecos(boolean podeAlterarPrecos) {
        this.podeAlterarPrecos = podeAlterarPrecos;
    }

    public boolean podeAlterarPrecos() {
        return podeAlterarPrecos;
    }

    private void exigirPermissao() {
        if (!podeAlterarPrecos) {
            throw new IllegalStateException("Apenas o gerente pode alterar preços e decidir sugestões.");
        }
    }

    /**
     * Informa de onde vêm as vendas usadas na análise de oferta x demanda
     * (necessário para {@link #gerarSugestoes(int)}).
     */
    public void setVendaController(VendaController vendaController) {
        this.vendaController = vendaController;
    }

    /**
     * Gera sugestões de preço analisando as vendas dos últimos {@code dias} dias.
     * As sugestões pendentes de análises anteriores são descartadas para não duplicar itens.
     */
    public List<SugestaoPreco> gerarSugestoes(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("O período em dias deve ser maior que zero.");
        }
        sugestoesPorId.values().removeIf(s -> s.getStatus() == SugestaoPreco.StatusSugestao.PENDENTE);

        LocalDateTime limite = LocalDateTime.now().minusDays(dias);
        List<ItemVenda> itens = new ArrayList<>();
        if (vendaController != null) {
            for (Venda venda : vendaController.listarVendasRegistradas()) {
                if (venda != null && venda.getData() != null && !venda.getData().isBefore(limite)) {
                    itens.addAll(venda.getItens());
                }
            }
        }
        return gerarSugestoesPorItensVendidos(dias, itens);
    }

    /**
     * Altera manualmente o preço de um produto e registra a mudança no histórico.
     *
     * @throws PrecoInvalidoException se o preço for zero/negativo, menor que o custo ou igual ao atual
     */
    public HistoricoPreco alterarPreco(String codigoProduto, double novoPreco) throws PrecoInvalidoException {
        exigirPermissao();
        Produto produto = estoqueController.buscarProdutoPorCodigo(codigoProduto);
        double precoAnterior = produto.getPrecoUnitario();
        double precoFinal = arredondarMoeda(novoPreco);

        if (Math.abs(precoFinal - precoAnterior) < 0.01) {
            throw new PrecoInvalidoException("O novo preço é igual ao preço atual.");
        }

        produto.setPrecoUnitario(precoFinal); // valida: > 0 e >= custo
        estoqueController.sincronizarProduto(produto);

        HistoricoPreco registro = new HistoricoPreco(produto, precoAnterior, precoFinal, LocalDateTime.now());
        historicoPrecos.add(registro);
        return registro;
    }

    public HistoricoPreco aprovarSugestao(String idSugestao) throws PrecoInvalidoException {
        exigirPermissao();
        SugestaoPreco sugestao = buscarSugestaoObrigatoria(idSugestao);
        Produto produto = sugestao.getProduto();

        if (produto == null) {
            throw new PrecoInvalidoException("A sugestão não possui um produto associado.");
        }

        double precoAnterior = produto.getPrecoUnitario();
        double novoPreco = arredondarMoeda(sugestao.getPrecoSugerido());

        if (novoPreco <= 0.0 || novoPreco < produto.getCusto()) {
            throw new PrecoInvalidoException(
                    String.format(Locale.ROOT, "Preço sugerido inválido (%.2f) para o produto '%s'.",
                            novoPreco, produto.getCodigo())
            );
        }

        produto.setPrecoUnitario(novoPreco);
        sugestao.aprovar();
        estoqueController.sincronizarProduto(produto);

        HistoricoPreco registro = new HistoricoPreco(
                produto,
                precoAnterior,
                novoPreco,
                LocalDateTime.now()
        );
        historicoPrecos.add(registro);
        return registro;
    }

    public void rejeitarSugestao(String idSugestao) {
        exigirPermissao();
        SugestaoPreco sugestao = buscarSugestaoObrigatoria(idSugestao);
        sugestao.rejeitar();
    }

    public List<SugestaoPreco> listarSugestoes() {
        return Collections.unmodifiableList(new ArrayList<>(sugestoesPorId.values()));
    }

    public List<HistoricoPreco> listarHistoricoPrecos() {
        return Collections.unmodifiableList(historicoPrecos);
    }

    private double calcularPrecoSugerido(Produto produto, int estoque, int vendidas) {
        double precoAtual = produto.getPrecoUnitario();

        // 1) Perecível perto de vencer: desconto para escoar (nunca abaixo do custo).
        if (venceEmBreve(produto, estoque)) {
            double pisoCusto = Math.max(produto.getCusto(), 0.01);
            return Math.max(precoAtual * (1.0 - DESCONTO_VALIDADE), pisoCusto);
        }

        // 2) Alta demanda: vendeu e o estoque acabou ou as vendas superam o estoque atual.
        boolean altaDemanda = vendidas > 0
                && (estoque == 0 || vendidas >= estoque * fatorAltaDemanda);
        if (altaDemanda) {
            return precoAtual * (1.0 + percentualAumento);
        }

        // 3) Baixa demanda: muito estoque parado. Quem está abaixo do mínimo precisa de reposição, não de desconto.
        boolean baixaDemanda = estoque > 0
                && !produto.estaAbaixoDoEstoqueMinimo()
                && vendidas <= estoque * fatorBaixaDemanda;
        if (baixaDemanda) {
            double pisoCusto = Math.max(produto.getCusto(), 0.01);
            return Math.max(precoAtual * (1.0 - percentualReducao), pisoCusto);
        }

        return -1.0;
    }

    private boolean venceEmBreve(Produto produto, int estoque) {
        return estoque > 0 && produto instanceof Perecivel perecivel
                && perecivel.proximoDoVencimento(DIAS_ALERTA_VALIDADE);
    }

    private String montarMotivo(Produto produto,
                                int estoque,
                                int vendidas,
                                int diasAnalisados,
                                boolean ehAumento) {
        if (!ehAumento && venceEmBreve(produto, estoque)) {
            Perecivel perecivel = (Perecivel) produto;
            long dias = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), perecivel.getDataValidade());
            return String.format("Perecível vence em %d dia(s) (%s) | %d em estoque: desconto para escoar",
                    dias, perecivel.getDataValidade().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")), estoque);
        }
        StringBuilder sb = new StringBuilder();
        if (ehAumento) {
            sb.append(String.format("Oferta baixa vs. procura em %d dias (%d vendidos, %d em estoque)",
                    diasAnalisados, vendidas, estoque));
            if (vendidas >= LIMIAR_VOLUME_ATACADO && politicaPadrao instanceof PrecoPorQuantidade) {
                sb.append(" | Volume compatível com faixa de quantidade");
            }
        } else {
            sb.append(String.format("Estoque elevado vs. baixa saída em %d dias (%d vendidos, %d em estoque)",
                    diasAnalisados, vendidas, estoque));
        }
        return sb.toString();
    }

    private SugestaoPreco buscarSugestaoObrigatoria(String idSugestao) {
        if (idSugestao == null || idSugestao.isBlank()) {
            throw new IllegalArgumentException("O ID da sugestão não pode ser vazio.");
        }
        SugestaoPreco sugestao = sugestoesPorId.get(idSugestao.trim().toUpperCase(Locale.ROOT));
        if (sugestao == null) {
            throw new IllegalArgumentException("Sugestão não encontrada para o ID: " + idSugestao);
        }
        return sugestao;
    }

    private void validarPercentual(double valor, String nomeCampo) {
        if (valor <= 0.0 || valor >= 1.0) {
            throw new IllegalArgumentException(
                    "O " + nomeCampo + " deve estar entre 0 (exclusivo) e 1 (exclusivo)."
            );
        }
    }

    private double arredondarMoeda(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}