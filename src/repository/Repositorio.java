package repository;

import java.util.List;

public interface Repositorio<T, ID> {
    public void salvar(T entidade);
    public List<T> listarTodos();
}