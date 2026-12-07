package controller;

/**
 * Uma linha dos relatórios exibidos em tabela na tela de Relatórios.
 */
public record ItemRelatorio(String codigo, String nome, int estoque, int minimo, double preco, int vendidos) {
}
