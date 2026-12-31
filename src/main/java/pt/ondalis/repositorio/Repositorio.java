package pt.ondalis.repositorio;

import java.util.List;
import java.util.Optional;

public interface Repositorio<T, ID> {

    void guardar(T entidade);

    Optional<T> procurarPorId(ID id);

    List<T> listarTodos();

    void removerPorId(ID id);

    boolean estaVazio();
}
