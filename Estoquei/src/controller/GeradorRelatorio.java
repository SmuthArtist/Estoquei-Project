package controller;

import model.Produto;
import model.Venda;
import model.PoliticaDePreco;
import model.PrecoPromocional;
import model.Repositorio;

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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

public class GeradorRelatorio {

    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Repositorio<Produto, String> produtoRepo;
    private final Repositorio<Venda, String> vendaRepo;
    private final PoliticaDePreco politicaPromo;
    private final double fatorExcesso;

    public GeradorRelatorio(Repositorio<Produto, String> produtoRepo,
                            Repositorio<Venda, String> vendaRepo,
                            PoliticaDePreco politicaPromo) {
        this.produtoRepo = Objects.requireNonNull(produtoRepo, "O repositório de produtos não pode ser nulo.");
        this.vendaRepo = Objects.requireNonNull(vendaRepo, "O repositório de vendas não pode ser nulo.");
        this.politicaPromo = politicaPromo;
        this.fatorExcesso = 2.5;
    }

    /** Gera o relatório completo (todas as seções) em texto. */
    public String gerar(String periodo, LocalDate ref) {
        return gerar(TipoRelatorio.COMPLETO, periodo, ref);
    }

    /** Gera o relatório em texto, incluindo apenas a(s) seção(ões) do tipo escolhido. */
    public String gerar(TipoRelatorio tipoRelatorio, String periodo, LocalDate ref) {
        TipoRelatorio escolhido = (tipoRelatorio != null) ? tipoRelatorio : TipoRelatorio.COMPLETO;
        String tipo = normalizarPeriodo(periodo);
        LocalDate data = (ref != null) ? ref : LocalDate.now();

        LocalDate[] intervalo = intervalo(tipo, data);
        LocalDate dataInicio = intervalo[0];
        LocalDate dataFim = intervalo[1];

        List<Produto> produtos = safeList(produtoRepo.listarTodos());
        Map<String, Integer> vendidosPorCodigo = vendidosNoPeriodo(dataInicio, dataFim);

        List<Produto> maisVendidos = mergeSort(
                produtos.stream()
                        .filter(p -> p != null && p.getCodigo() != null
                                && vendidosPorCodigo.containsKey(normalizarCodigo(p.getCodigo())))
                        .toList(),
                Comparator.comparingInt((Produto p) -> vendidosPorCodigo.getOrDefault(normalizarCodigo(p.getCodigo()), 0))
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
                        .filter(this::estaEmPromocao)
                        .toList(),
                porNome
        );

        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO ").append(tipo).append(" - ").append(escolhido.getTitulo()).append(" ===\n");
        sb.append("Período: ").append(dataInicio.format(FMT_DATA))
          .append(" a ").append(dataFim.format(FMT_DATA)).append("\n\n");

        if (escolhido == TipoRelatorio.COMPLETO || escolhido == TipoRelatorio.MAIS_VENDIDOS) {
            sb.append("[MAIS VENDIDOS]\n");
            if (maisVendidos.isEmpty()) {
                sb.append("Nenhuma venda no período.\n");
            } else {
                maisVendidos.forEach(p -> sb.append(String.format(PT_BR, "- [%s] %s: %d un.%n",
                        p.getCodigo(), p.getNome(), vendidosPorCodigo.get(normalizarCodigo(p.getCodigo())))));
            }
        }

        if (escolhido == TipoRelatorio.COMPLETO || escolhido == TipoRelatorio.EM_FALTA) {
            sb.append("\n[EM FALTA]\n");
            if (emFalta.isEmpty()) {
                sb.append("Nenhum produto em falta.\n");
            } else {
                emFalta.forEach(p -> sb.append(String.format(PT_BR, "- [%s] %s (Atual: %d | Mín: %d)%n",
                        p.getCodigo(), p.getNome(), p.getQuantidade(), p.getEstoqueMinimo())));
            }
        }

        if (escolhido == TipoRelatorio.COMPLETO || escolhido == TipoRelatorio.EM_EXCESSO) {
            sb.append("\n[EM EXCESSO]\n");
            if (emExcesso.isEmpty()) {
                sb.append("Nenhum produto em excesso.\n");
            } else {
                emExcesso.forEach(p -> sb.append(String.format(PT_BR, "- [%s] %s (Atual: %d | Mín: %d)%n",
                        p.getCodigo(), p.getNome(), p.getQuantidade(), p.getEstoqueMinimo())));
            }
        }

        if (escolhido == TipoRelatorio.COMPLETO || escolhido == TipoRelatorio.EM_PROMOCAO) {
            sb.append("\n[EM PROMOÇÃO]\n");
            if (emPromocao.isEmpty()) {
                sb.append("Nenhum produto em promoção.\n");
            } else {
                emPromocao.forEach(p -> sb.append(String.format(PT_BR, "- [%s] %s (R$ %.2f)%n",
                        p.getCodigo(), p.getNome(), p.getPrecoUnitario())));
            }
        }

        return sb.toString();
    }

    /**
     * Lista os itens de um relatório para exibir em tabela (tela de Relatórios).
     * Usa os mesmos critérios do texto gerado por {@link #gerar(String, LocalDate)}.
     */
    public List<ItemRelatorio> listarItens(TipoRelatorio tipo, String periodo, LocalDate ref) {
        TipoRelatorio tipoSeguro = (tipo != null) ? tipo : TipoRelatorio.COMPLETO;
        LocalDate data = (ref != null) ? ref : LocalDate.now();
        LocalDate[] intervalo = intervalo(normalizarPeriodo(periodo), data);

        Map<String, Integer> vendidos = vendidosNoPeriodo(intervalo[0], intervalo[1]);
        List<Produto> produtos = safeList(produtoRepo.listarTodos()).stream()
                .filter(p -> p != null && p.getCodigo() != null)
                .filter(p -> switch (tipoSeguro) {
                    case COMPLETO -> true;
                    case MAIS_VENDIDOS -> vendidos.containsKey(normalizarCodigo(p.getCodigo()));
                    case EM_FALTA -> p.getQuantidade() == 0 || p.estaAbaixoDoEstoqueMinimo();
                    case EM_EXCESSO -> p.getQuantidade() > Math.max(p.getEstoqueMinimo(), 1) * fatorExcesso;
                    case EM_PROMOCAO -> estaEmPromocao(p);
                })
                .toList();

        List<ItemRelatorio> itens = new ArrayList<>();
        for (Produto p : produtos) {
            itens.add(new ItemRelatorio(
                    p.getCodigo(),
                    p.getNome(),
                    p.getQuantidade(),
                    p.getEstoqueMinimo(),
                    p.getPrecoUnitario(),
                    vendidos.getOrDefault(normalizarCodigo(p.getCodigo()), 0)));
        }

        Comparator<ItemRelatorio> comparador = (tipoSeguro == TipoRelatorio.MAIS_VENDIDOS)
                ? Comparator.comparingInt(ItemRelatorio::vendidos).reversed()
                : Comparator.comparing(i -> i.nome() == null ? "" : i.nome().toLowerCase(PT_BR));
        return mergeSort(itens, comparador);
    }

    private String normalizarPeriodo(String periodo) {
        String tipo = (periodo == null || periodo.isBlank()) ? "DIARIO" : periodo.trim().toUpperCase(Locale.ROOT);
        return switch (tipo) {
            case "SEMANAL", "MENSAL", "ANUAL" -> tipo;
            default -> "DIARIO";
        };
    }

    /** Retorna {início, fim} do período em torno da data de referência. */
    private LocalDate[] intervalo(String periodoNormalizado, LocalDate data) {
        return switch (periodoNormalizado) {
            case "SEMANAL" -> new LocalDate[]{data.minusDays(6), data};
            case "MENSAL" -> new LocalDate[]{data.withDayOfMonth(1), data.withDayOfMonth(data.lengthOfMonth())};
            case "ANUAL" -> new LocalDate[]{data.withDayOfYear(1), data.withDayOfYear(data.lengthOfYear())};
            default -> new LocalDate[]{data, data};
        };
    }

    private Map<String, Integer> vendidosNoPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        Map<String, Integer> vendidosPorCodigo = new LinkedHashMap<>();
        safeList(vendaRepo.listarTodos()).stream()
                .filter(Objects::nonNull)
                .map(v -> Map.entry(v, toLocalDate(v.getData())))
                .filter(entry -> entry.getValue() != null)
                .filter(entry -> !entry.getValue().isBefore(dataInicio) && !entry.getValue().isAfter(dataFim))
                .map(Map.Entry::getKey)
                .flatMap(v -> v.getItens() != null ? v.getItens().stream() : Stream.empty())
                .filter(i -> i != null && i.getProduto() != null && i.getProduto().getCodigo() != null)
                .forEach(i -> vendidosPorCodigo.merge(
                        normalizarCodigo(i.getProduto().getCodigo()),
                        i.getQuantidade(),
                        Integer::sum
                ));
        return vendidosPorCodigo;
    }

    /** Em promoção: o produto tem política promocional própria ou a política geral é promocional. */
    private boolean estaEmPromocao(Produto p) {
        return p != null
                && (p.getPoliticaDePreco() instanceof PrecoPromocional || politicaPromo instanceof PrecoPromocional);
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
    public Produto buscaBinariaPorCodigo(List<Produto> ordenados, String codigo) {
        if (ordenados == null || ordenados.isEmpty() || codigo == null || codigo.isBlank()) {
            return null;
        }
        int ini = 0, fim = ordenados.size() - 1;
        String alvo = normalizarCodigo(codigo);
        while (ini <= fim) {
            int meio = ini + (fim - ini) / 2;
            Produto atual = ordenados.get(meio);
            String codAtual = atual.getCodigo() == null ? "" : normalizarCodigo(atual.getCodigo());
            int cmp = codAtual.compareTo(alvo);
            if (cmp == 0) return atual;
            if (cmp < 0) ini = meio + 1;
            else fim = meio - 1;
        }
        return null;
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

    private String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);
    }

}