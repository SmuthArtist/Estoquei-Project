package model;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public class RepositorioArquivo<T extends Serializable, ID> implements Repositorio<T, ID> {

    private final File arquivo;
    private final Function<T, ID> extratorId;
    private final List<T> cache;

    public RepositorioArquivo(String caminhoArquivo, Function<T, ID> extratorId) {
        Objects.requireNonNull(caminhoArquivo, "O caminho do arquivo não pode ser nulo.");
        this.extratorId = Objects.requireNonNull(extratorId, "O extrator de ID não pode ser nulo.");
        this.arquivo = new File(caminhoArquivo);
        this.cache = new ArrayList<>(carregarDoDisco());
    }

    @Override
    public void salvar(T entidade) {
        Objects.requireNonNull(entidade, "A entidade não pode ser nula.");
        ID id = extratorId.apply(entidade);
        removerSeExistir(id);
        cache.add(entidade);
        persistirNoDisco();
    }

    @Override
    public void atualizar(T entidade) {
        Objects.requireNonNull(entidade, "A entidade não pode ser nula.");
        ID id = extratorId.apply(entidade);
        for (int i = 0; i < cache.size(); i++) {
            ID idAtual = extratorId.apply(cache.get(i));
            if (Objects.equals(idAtual, id)) {
                cache.set(i, entidade);
                persistirNoDisco();
                return;
            }
        }
        cache.add(entidade);
        persistirNoDisco();
    }

    @Override
    public void removerPorId(ID id) {
        if (id == null) {
            return;
        }
        boolean removeu = cache.removeIf(item -> Objects.equals(extratorId.apply(item), id));
        if (removeu) {
            persistirNoDisco();
        }
    }

    @Override
    public Optional<T> buscarPorId(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return cache.stream()
                .filter(item -> Objects.equals(extratorId.apply(item), id))
                .findFirst();
    }

    @Override
    public List<T> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(cache));
    }

    private void removerSeExistir(ID id) {
        if (id != null) {
            cache.removeIf(item -> Objects.equals(extratorId.apply(item), id));
        }
    }

    @SuppressWarnings("unchecked")
    private List<T> carregarDoDisco() {
        if (!arquivo.exists() || arquivo.length() == 0) {
            return List.of();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            Object lido = ois.readObject();
            if (lido instanceof List<?> lista) {
                List<T> resultado = new ArrayList<>();
                for (Object obj : lista) {
                    resultado.add((T) obj);
                }
                return resultado;
            }
            return List.of();
        } catch (EOFException e) {
            return List.of();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Erro ao carregar dados de " + arquivo.getAbsolutePath(), e);
        }
    }

    private void persistirNoDisco() {
        File pai = arquivo.getParentFile();
        if (pai != null && !pai.exists() && !pai.mkdirs()) {
            throw new IllegalStateException("Não foi possível criar o diretório: " + pai.getAbsolutePath());
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            oos.writeObject(new ArrayList<>(cache));
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao salvar dados em " + arquivo.getAbsolutePath(), e);
        }
    }
}