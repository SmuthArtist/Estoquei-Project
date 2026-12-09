package model;

import java.util.List;
import java.util.Optional;

public interface Repositorio<T, ID> {

    void salvar(T entidade);

    void atualizar(T entidade);

    void removerPorId(ID id);

    Optional<T> buscarPorId(ID id);

    List<T> listarTodos();
}