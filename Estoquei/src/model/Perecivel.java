package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Perecivel extends Produto {

    private LocalDate dataValidade;

    public Perecivel(String codigo,
                     String nome,
                     double precoUnitario,
                     double custo,
                     int quantidade,
                     int estoqueMinimo,
                     Fornecedor fornecedor,
                     Categoria categoria,
                     LocalDate dataValidade) {
        super(codigo, nome, precoUnitario, custo, quantidade, estoqueMinimo, fornecedor, categoria);
        setDataValidade(dataValidade);
    }

    @Override
    public String getTipoProduto() {
        return "Perecível";
    }

    public boolean estaVencido() {
        return dataValidade != null && LocalDate.now().isAfter(dataValidade);
    }

    public boolean proximoDoVencimento(int diasLimite) {
        if (dataValidade == null || diasLimite < 0) {
            return false;
        }
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), dataValidade);
        return diasRestantes >= 0 && diasRestantes <= diasLimite;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public void setDataValidade(LocalDate dataValidade) {
        if (dataValidade == null) {
            throw new IllegalArgumentException("A data de validade não pode ser nula.");
        }
        this.dataValidade = dataValidade;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String statusValidade = "";

        if (estaVencido()) {
            statusValidade = " [VENCIDO]";
        } else if (proximoDoVencimento(5)) {
            statusValidade = " [VENCE EM BREVE]";
        }

        String validadeFormatada = (dataValidade != null) ? dataValidade.format(fmt) : "Sem data";
        return super.toString() + " | Validade: " + validadeFormatada + statusValidade;
    }
}