package pt.ondalis.repositorio;

import pt.ondalis.seguranca.Utilizador;

import java.util.List;
import java.util.Optional;

public interface RepositorioUtilizadores {
    void guardar(Utilizador utilizador);
    Optional<Utilizador> procurarPorNome(String nome);
    List<Utilizador> listarTodos();
    boolean estaVazio();
}