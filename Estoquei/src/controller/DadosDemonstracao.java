package controller;

import model.EstoqueInsuficienteException;
import model.Categoria;
import model.Fornecedor;
import model.ItemVenda;
import model.NaoPerecivel;
import model.Perecivel;
import model.Produto;
import model.Venda;
import model.PrecoPromocional;
import model.Repositorio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Dados de exemplo para a apresentação. Só são criados quando ainda não existe
 * nenhum produto gravado (primeira execução ou pasta "dados" apagada).
 */
public final class DadosDemonstracao {

    private DadosDemonstracao() {
    }

    /** Grava produtos e vendas de dias anteriores. Retorna true se criou dados. */
    public static boolean semearBase(Repositorio<Produto, String> produtos, Repositorio<Venda, String> vendas) {
        if (!produtos.listarTodos().isEmpty()) {
            return false;
        }

        Fornecedor sol = new Fornecedor("F01", "Distribuidora Sol", "12.345.678/0001-90", "(71) 3333-1111", "contato@sol.com.br");
        Fornecedor bomPreco = new Fornecedor("F02", "Atacado Bom Preço", "98.765.432/0001-10", "(71) 3333-2222", "vendas@bompreco.com.br");
        Fornecedor valeVerde = new Fornecedor("F03", "Laticínios Vale Verde", "55.444.333/0001-22", "(71) 3333-3333", "pedidos@valeverde.com.br");

        Categoria bebidas = new Categoria("C01", "Bebidas");
        Categoria mercearia = new Categoria("C02", "Mercearia");
        Categoria limpeza = new Categoria("C03", "Limpeza");
        Categoria laticinios = new Categoria("C04", "Laticínios");
        Categoria higiene = new Categoria("C05", "Higiene");

        LocalDate hoje = LocalDate.now();

        Produto arroz = new NaoPerecivel("P001", "Arroz 5kg", 28.90, 21.00, 50, 10, bomPreco, mercearia);
        Produto feijao = new NaoPerecivel("P002", "Feijão 1kg", 8.50, 6.00, 14, 12, bomPreco, mercearia);
        Produto acucar = new NaoPerecivel("P003", "Açúcar 1kg", 5.20, 3.60, 8, 10, bomPreco, mercearia);
        Produto oleo = new NaoPerecivel("P004", "Óleo de soja 900ml", 7.80, 5.50, 0, 8, bomPreco, mercearia);
        Produto cafe = new NaoPerecivel("P005", "Café 500g", 18.90, 13.50, 20, 10, sol, mercearia);
        Produto refri = new NaoPerecivel("P006", "Refrigerante 2L", 9.50, 6.20, 70, 12, sol, bebidas);
        Produto agua = new NaoPerecivel("P007", "Água mineral 1,5L", 3.20, 1.80, 85, 20, sol, bebidas);
        Produto leite = new Perecivel("P008", "Leite integral 1L", 5.90, 4.30, 12, 15, valeVerde, laticinios, hoje.plusDays(20));
        Produto iogurte = new Perecivel("P009", "Iogurte natural 170g", 3.50, 2.20, 30, 10, valeVerde, laticinios, hoje.plusDays(5));
        Produto queijo = new Perecivel("P010", "Queijo mussarela 500g", 24.00, 17.50, 4, 6, valeVerde, laticinios, hoje.plusDays(12));
        Produto detergente = new NaoPerecivel("P011", "Detergente 500ml", 2.90, 1.70, 50, 15, sol, limpeza);
        Produto sabaoPo = new NaoPerecivel("P012", "Sabão em pó 1kg", 16.90, 11.80, 18, 8, sol, limpeza);
        Produto papel = new NaoPerecivel("P013", "Papel higiênico 12un", 21.90, 15.00, 9, 10, bomPreco, higiene);
        Produto sabonete = new NaoPerecivel("P014", "Sabonete 90g", 2.40, 1.30, 90, 20, sol, higiene);
        Produto macarrao = new NaoPerecivel("P015", "Macarrão 500g", 4.80, 3.10, 9, 12, bomPreco, mercearia);

        detergente.setPoliticaDePreco(new PrecoPromocional(0.15));
        sabonete.setPoliticaDePreco(new PrecoPromocional(0.20));

        Produto[] todos = {arroz, feijao, acucar, oleo, cafe, refri, agua, leite, iogurte, queijo,
                detergente, sabaoPo, papel, sabonete, macarrao};
        for (Produto p : todos) {
            produtos.salvar(p);
        }

        // Vendas de dias anteriores (aparecem nos relatórios semanal/mensal e nas sugestões de preço)
        registrarVendaPassada(vendas, "VND-DEMO01", hoje.minusDays(2), "Maria Souza", new ItemVenda(arroz, 6, arroz.getPrecoUnitario()),
                new ItemVenda(feijao, 10, feijao.getPrecoUnitario()));
        registrarVendaPassada(vendas, "VND-DEMO02", hoje.minusDays(5), "João Lima", new ItemVenda(refri, 12, refri.getPrecoUnitario()),
                new ItemVenda(papel, 6, papel.getPrecoUnitario()), new ItemVenda(leite, 14, leite.getPrecoUnitario()));
        registrarVendaPassada(vendas, "VND-DEMO03", hoje.minusDays(12), "cliente", new ItemVenda(cafe, 8, cafe.getPrecoUnitario()),
                new ItemVenda(acucar, 9, acucar.getPrecoUnitario()));
        return true;
    }

    /** Registra vendas de hoje pelo VendaController (baixam o estoque de verdade). */
    public static void semearVendasDeHoje(VendaController vendas) {
        try {
            vendas.iniciarVenda("cliente");
            vendas.adicionarItem("P002", 8);
            vendas.adicionarItem("P003", 5);
            vendas.adicionarItem("P005", 6);
            vendas.concluirVenda("Venda de demonstração");

            vendas.iniciarVenda("Maria Souza");
            vendas.adicionarItem("P001", 10);
            vendas.adicionarItem("P006", 10);
            vendas.adicionarItem("P007", 5);
            vendas.adicionarItem("P008", 5);
            vendas.concluirVenda("Venda de demonstração");

            vendas.iniciarVenda("cliente");
            vendas.adicionarItem("P009", 5);
            vendas.adicionarItem("P013", 4);
            vendas.adicionarItem("P011", 2);
            vendas.concluirVenda("Venda de demonstração");
        } catch (EstoqueInsuficienteException e) {
            throw new IllegalStateException("Falha ao criar vendas de demonstração: " + e.getMessage(), e);
        }
    }

    private static void registrarVendaPassada(Repositorio<Venda, String> vendas, String id, LocalDate dia,
                                           String cliente, ItemVenda... itens) {
        Venda venda = new Venda(id, LocalDateTime.of(dia, LocalTime.of(14, 30)), cliente);
        for (ItemVenda item : itens) {
            venda.adicionarItem(item);
        }
        vendas.salvar(venda);
    }
}
