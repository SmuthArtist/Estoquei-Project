package src.repository;

import java.util.ArrayList;
import java.util.List;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.File;
import java.io.IOException;
import model.Produto;
import model.Estoque;
import model.ProdutoPerecivel;

import java.io.Serializable;

public class Repositorio implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String caminhoGravacao = "dados_estoquei.dat";

    private List<Produto> produto;
    private List<ProdutoPerecivel> produtoPerecivel;
    private List<Estoque> estoque;

    public Repositorio() {
        this.produto = new ArrayList<>();
        this.produtoPerecivel = new ArrayList<>();
        this.estoque = new ArrayList<>();
        
    }

    public void salvar(){
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(caminhoGravacao))) {
            out.writeObject(this);
        } catch (IOException e) {
            System.err.println("Erro ao salvar arquivo: " + e.getMessage());
        }
    }

    public static Repositorio carregar(){
        File arquivo = new File(caminhoGravacao);

        if(!arquivo.exists()){
            return new Repositorio();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(arquivo))){
            return (Repositorio) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar os dados. Iniciando repositório vazio:" + e.getMessage());
            return new Repositorio();
        }
    }

    public List<Produto> getProduto() {
        return produto;
    }

    public List<ProdutoPerecivel> getProdutoPerecivel() {
        return produtoPerecivel;
    }

    public List<Estoque> getEstoque() {
        return estoque;
    }
}
