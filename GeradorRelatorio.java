package controller;

import model.ItemVenda;
import model.Produto;
import model.Venda;
import model.preco.PoliticaDePreco;
import model.preco.PrecoPromocional;
import model.relatorio.ItemRelatorio;
import repository.Repositorio;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class GeradorRelatorio {

    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Repositorio<Produto, Integer> produtoRepo;
    private final Repositorio<Venda, Integer> vendaRepo;
    private final PoliticaDePreco politicaPromo;
    private final double fatorExcesso;

    public GeradorRelatorio(Repositorio<Produto, Integer> produtoRepo,
                            Repositorio<Venda, Integer> vendaRepo,
                            PoliticaDePreco politicaPromo) {
        this.produtoRepo = Objects.requireNonNull(produtoRepo, "O repositório de produtos não pode ser nulo.");
        this.vendaRepo = Objects.requireNonNull(vendaRepo, "O repositório de vendas não pode ser nulo.");
        this.politicaPromo = politicaPromo;
        this.fatorExcesso = 2.5;
    }

    public List<ItemRelatorio> listarItens(TipoRelatorio tipo, String periodo, LocalDate ref) {
        TipoRelatorio tipoResolvido = (tipo != null) ? tipo : TipoRelatorio.COMPLETO;
        IntervaloPeriodo intervalo = resolverIntervalo(periodo, ref);

        List<Produto> produtos = safeList(produtoRepo.listarTodos());
        Map<Integer, Produto> produtosPorCodigo = mapearProdutosPorCodigo(produtos);
        Map<Integer, Integer> vendidosPorCodigo = calcularVendidosPorCodigo(
                intervalo.dataInicio(), intervalo.dataFim(), produtosPorCodigo
        );

        Comparator<Produto> porNome = Comparator.comparing(
                p -> p.getNome() == null ? "" : p.getNome().toLowerCase(PT_BR)
        );

        List<Produto> filtrados = switch (tipoResolvido) {
            case EM_FALTA -> mergeSort(
                    produtos.stream()
                            .filter(p -> p != null && (p.getQuantidade() == 0 || p.estaAbaixoDoEstoqueMinimo()))
                            .toList(),
                    porNome
            );
            case EM_EXCESSO -> mergeSort(
                    produtos.stream()
                            .filter(p -> p != null && p.getQuantidade() > Math.max(p.getEstoqueMinimo(), 1) * fatorExcesso)
                            .toList(),
                    porNome
            );
            case EM_PROMOCAO -> mergeSort(
                    produtos.stream()
                            .filter(p -> p != null && politicaPromo instanceof PrecoPromocional)
                            .toList(),
                    porNome
            );
            case MAIS_VENDIDOS -> mergeSort(
                    produtos.stream()
                            .filter(p -> p != null && vendidosPorCodigo.containsKey(p.getCodigo()))
                            .toList(),
                    Comparator.comparingInt((Produto p) -> vendidosPorCodigo.getOrDefault(p.getCodigo(), 0))
                            .reversed()
            );
            case COMPLETO -> mergeSort(
                    produtos.stream()
                            .filter(Objects::nonNull)
                            .toList(),
                    porNome
            );
        };

        List<ItemRelatorio> itens = new ArrayList<>(filtrados.size());
        for (Produto p : filtrados) {
            int qtdVendida = vendidosPorCodigo.getOrDefault(p.getCodigo(), 0);
            itens.add(new ItemRelatorio(
                    p.getCodigo(),
                    p.getNome(),
                    p.getQuantidade(),
                    p.getEstoqueMinimo(),
                    p.getPrecoUnitario(),
                    qtdVendida
            ));
        }
        return itens;
    }

    public String gerar(String periodo, LocalDate ref) {
        IntervaloPeriodo intervalo = resolverIntervalo(periodo, ref);

        List<Produto> produtos = safeList(produtoRepo.listarTodos());
        Map<Integer, Produto> produtosPorCodigo = mapearProdutosPorCodigo(produtos);
        Map<Integer, Integer> vendidosPorCodigo = calcularVendidosPorCodigo(
                intervalo.dataInicio(), intervalo.dataFim(), produtosPorCodigo
        );

        List<Produto> maisVendidos = mergeSort(
                produtos.stream()
                        .filter(p -> p != null && vendidosPorCodigo.containsKey(p.getCodigo()))
                        .toList(),
                Comparator.comparingInt((Produto p) -> vendidosPorCodigo.getOrDefault(p.getCodigo(), 0))
                        .reversed()
        );

        Comparator<Produto> porNome = Comparator.comparing(
                p -> p.getNome() == null ? "" : p.getNome().toLowerCase(PT_BR)
        );

        List<Produto> emFalta = mergeSort(
                produtos.stream()
                        .filter(p -> p != null && (p.getQuantidade() == 0 || p.estaAbaixoDoEstoqueMinimo()))
                        .toList(),
                porNome
        );

        List<Produto> emExcesso = mergeSort(
                produtos.stream()
                        .filter(p -> p != null && p.getQuantidade() > Math.max(p.getEstoqueMinimo(), 1) * fatorExcesso)
                        .toList(),
                porNome
        );

        List<Produto> emPromocao = mergeSort(
                produtos.stream()
                        .filter(p -> p != null && politicaPromo instanceof PrecoPromocional)
                        .toList(),
                porNome
        );

        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO ").append(intervalo.rotuloPeriodo()).append(" ===\n");
        sb.append("Período: ").append(intervalo.dataInicio().format(FMT_DATA))
          .append(" a ").append(intervalo.dataFim().format(FMT_DATA)).append("\n\n");

        sb.append("[MAIS VENDIDOS]\n");
        if (maisVendidos.isEmpty()) {
            sb.append("Nenhuma venda no período.\n");
        } else {
            maisVendidos.forEach(p -> sb.append(String.format(PT_BR, "- [%d] %s: %d un.%n",
                    p.getCodigo(), p.getNome(), vendidosPorCodigo.get(p.getCodigo()))));
        }

        sb.append("\n[EM FALTA]\n");
        if (emFalta.isEmpty()) {
            sb.append("Nenhum produto em falta.\n");
        } else {
            emFalta.forEach(p -> sb.append(String.format(PT_BR, "- [%d] %s (Atual: %d | Mín: %d)%n",
                    p.getCodigo(), p.getNome(), p.getQuantidade(), p.getEstoqueMinimo())));
        }

        sb.append("\n[EM EXCESSO]\n");
        if (emExcesso.isEmpty()) {
            sb.append("Nenhum produto em excesso.\n");
        } else {
            emExcesso.forEach(p -> sb.append(String.format(PT_BR, "- [%d] %s (Atual: %d | Mín: %d)%n",
                    p.getCodigo(), p.getNome(), p.getQuantidade(), p.getEstoqueMinimo())));
        }

        sb.append("\n[EM PROMOÇÃO]\n");
        if (emPromocao.isEmpty()) {
            sb.append("Nenhum produto em promoção.\n");
        } else {
            emPromocao.forEach(p -> sb.append(String.format(PT_BR, "- [%d] %s (R$ %.2f)%n",
                    p.getCodigo(), p.getNome(), p.getPrecoUnitario())));
        }

        return sb.toString();
    }

    public File salvarTxt(String conteudo, File arquivo) throws IOException {
        Objects.requireNonNull(conteudo, "O conteúdo do relatório não pode ser nulo.");
        Objects.requireNonNull(arquivo, "O arquivo de destino não pode ser nulo.");

        File destino = arquivo.getName().toLowerCase(Locale.ROOT).endsWith(".txt")
                ? arquivo
                : new File(arquivo.getAbsolutePath() + ".txt");

        if (destino.getParentFile() != null && !destino.getParentFile().exists()) {
            destino.getParentFile().mkdirs();
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            bw.write(conteudo);
        }
        return destino;
    }

    /**
     * Ordena uma lista usando Merge Sort.
     *
     * <p><b>Complexidade:</b> Tempo O(n log n) nos casos melhor, médio e pior; Espaço auxiliar O(n).</p>
     */
    public <T> List<T> mergeSort(List<T> lista, Comparator<T> comp) {
        Objects.requireNonNull(comp, "O comparador não pode ser nulo.");
        if (lista == null || lista.size() <= 1) {
            return lista == null ? List.of() : new ArrayList<>(lista);
        }
        List<T> copia = new ArrayList<>(lista);
        int meio = copia.size() / 2;
        List<T> esq = mergeSort(copia.subList(0, meio), comp);
        List<T> dir = mergeSort(copia.subList(meio, copia.size()), comp);
        return intercalar(esq, dir, comp);
    }

    private <T> List<T> intercalar(List<T> esq, List<T> dir, Comparator<T> comp) {
        List<T> res = new ArrayList<>(esq.size() + dir.size());
        int i = 0, j = 0;
        while (i < esq.size() && j < dir.size()) {
            res.add(comp.compare(esq.get(i), dir.get(j)) <= 0 ? esq.get(i++) : dir.get(j++));
        }
        while (i < esq.size()) res.add(esq.get(i++));
        while (j < dir.size()) res.add(dir.get(j++));
        return res;
    }

    /**
     * Busca binária em uma lista de produtos previamente ordenada por código.
     *
     * <p><b>Complexidade:</b> Tempo O(log n) médio/pior caso, O(1) melhor caso; Espaço O(1).</p>
     */
    public Produto buscaBinariaPorCodigo(List<Produto> ordenados, int codigo) {
        if (ordenados == null || ordenados.isEmpty() || codigo <= 0) {
            return null;
        }
        int ini = 0, fim = ordenados.size() - 1;
        while (ini <= fim) {
            int meio = ini + (fim - ini) / 2;
            Produto atual = ordenados.get(meio);
            int cmp = Integer.compare(atual.getCodigo(), codigo);
            if (cmp == 0) return atual;
            if (cmp < 0) ini = meio + 1;
            else fim = meio - 1;
        }
        return null;
    }

    private IntervaloPeriodo resolverIntervalo(String periodo, LocalDate ref) {
        String tipo = (periodo == null || periodo.isBlank()) ? "DIARIO" : periodo.trim().toUpperCase(Locale.ROOT);
        LocalDate data = (ref != null) ? ref : LocalDate.now();

        LocalDateTime inicio;
        LocalDateTime fim = data.atTime(LocalTime.MAX);

        switch (tipo) {
            case "SEMANAL" -> inicio = data.minusDays(6).atStartOfDay();
            case "MENSAL" -> {
                inicio = data.withDayOfMonth(1).atStartOfDay();
                fim = data.withDayOfMonth(data.lengthOfMonth()).atTime(LocalTime.MAX);
            }
            case "ANUAL" -> {
                inicio = data.withDayOfYear(1).atStartOfDay();
                fim = data.withDayOfYear(data.lengthOfYear()).atTime(LocalTime.MAX);
            }
            default -> {
                tipo = "DIARIO";
                inicio = data.atStartOfDay();
            }
        }

        return new IntervaloPeriodo(tipo, inicio.toLocalDate(), fim.toLocalDate());
    }

    private Map<Integer, Produto> mapearProdutosPorCodigo(List<Produto> produtos) {
        Map<Integer, Produto> produtosPorCodigo = new HashMap<>();
        for (Produto p : produtos) {
            if (p != null) {
                produtosPorCodigo.putIfAbsent(p.getCodigo(), p);
            }
        }
        return produtosPorCodigo;
    }

    private Map<Integer, Integer> calcularVendidosPorCodigo(LocalDate dataInicio,
                                                            LocalDate dataFim,
                                                            Map<Integer, Produto> produtosPorCodigo) {
        Map<Integer, Integer> vendidosPorCodigo = new LinkedHashMap<>();
        for (Venda v : safeList(vendaRepo.listarTodos())) {
            if (v == null) {
                continue;
            }
            LocalDate dataVenda = toLocalDate(v.getData());
            if (dataVenda == null || dataVenda.isBefore(dataInicio) || dataVenda.isAfter(dataFim)) {
                continue;
            }
            for (ItemVenda item : safeList(v.getItens())) {
                if (item != null && produtosPorCodigo.containsKey(item.getCodigo())) {
                    vendidosPorCodigo.merge(item.getCodigo(), item.getQuantidade(), Integer::sum);
                }
            }
        }
        return vendidosPorCodigo;
    }

    private LocalDate toLocalDate(Object valorData) {
        if (valorData == null) {
            return null;
        }
        if (valorData instanceof LocalDate ld) {
            return ld;
        }
        if (valorData instanceof LocalDateTime ldt) {
            return ldt.toLocalDate();
        }
        if (valorData instanceof Instant inst) {
            return inst.atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (valorData instanceof Date date) {
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (valorData instanceof String texto) {
            String limpa = texto.trim();
            if (limpa.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(limpa, FMT_DATA);
            } catch (DateTimeParseException ignored) {
                try {
                    return LocalDate.parse(limpa, DateTimeFormatter.ISO_LOCAL_DATE);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        }
        return null;
    }

    private <T> List<T> safeList(List<T> list) {
        return list != null ? list : List.of();
    }

    private record IntervaloPeriodo(String rotuloPeriodo, LocalDate dataInicio, LocalDate dataFim) {
    }
}
