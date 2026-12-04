package repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class RepositorioArquivo<T extends Serializable, ID> implements Repositorio<T, ID> {
    private final String caminhoArquivo;
    private final List<T> dados;
    
    public RepositorioArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
        
        File arquivo = new File(caminhoArquivo);
        if(arquivo.getParentFile() != null){
            arquivo.getParentFile().mkdirs();
        }
        
        this.dados = carregar();
    }

    @Override
    public void salvar(T entidade){
        if (entidade != null){
            dados.add(entidade);
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(caminhoArquivo))) {
            out.writeObject(dados);
        } catch (IOException e) {
            System.err.println("Erro ao salvar arquivo: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private List<T> carregar(){
        File arquivo = new File(this.caminhoArquivo);

        if(!arquivo.exists()){
            return new ArrayList<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(this.caminhoArquivo))){
            return (List<T>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar os dados. Iniciando repositório vazio:" + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(this.dados);
    }
}
